package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.result.FilePart;
import com.topview.result.ParseResult;
import com.topview.result.Result;
import com.topview.server.VideoServer;
import com.topview.util.JsonUtil;
import com.topview.utils.FileUtil;
import com.topview.vo.UploadVO;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class VideoServerImpl implements VideoServer {

    public static final String BASE_URL = "http://localhost:8086";
    public static final String IMAGE_PATH = "uploads/covers/";
    public static final String VIDEO_PATH = "uploads/videos/";
    @Autowired
    private VideoMapper videoMapper;

    @Override
    public Result<UploadVO> upload(ParseResult parse) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) return Result.error("请先登录");
        
        Map<String, String> fields = parse.getFields();
        Map<String, FilePart> files = parse.getFiles();
        UploadVO uploadVO = new UploadVO();
        String videoName = fields.get("video_name");
        if (videoName == null) return Result.error("请上传视频名字");
        uploadVO.setVideoName(videoName);
        FilePart videoCover = files.get("video_cover");
        if (videoCover != null) {
            byte[] coverData = videoCover.getData();
            if (coverData != null && coverData.length > 0) {
                if (videoCover.getContentType() == null || !videoCover.getContentType().startsWith("image")) {
                    return Result.error("传过来的视频封面不是图片");
                }
                String coverExt = getSafeExtension(videoCover.getFilename(), ".jpg");
                String coverUuid = UUID.nameUUIDFromBytes(coverData) + coverExt;
                try {
                    FileUtil.write(coverData, IMAGE_PATH, coverUuid);
                    uploadVO.setVideoCover(BASE_URL + "/static/covers/" + coverUuid);
                } catch (IOException e) {
                    return Result.error("封面保存失败: " + e.getMessage());
                }
            }
        }
        FilePart video = files.get("video");
        if (video == null) return Result.error("请传过来视频文件");
        if(video.getContentType() == null || !video.getContentType().startsWith("video")) return Result.error("请传过来合适格式的文件");
        byte[] videoData = video.getData();
        if(videoData == null || videoData.length == 0) return Result.error("文件不存在");
        String videoExt = getSafeExtension(video.getFilename(), ".mp4");
        String videoUuid = UUID.nameUUIDFromBytes(videoData) + videoExt;
        try {
            FileUtil.write(videoData, VIDEO_PATH, videoUuid);
            
            File videoFile = new File(VIDEO_PATH + videoUuid);
            int duration = getVideoDuration(videoFile);
            long fileSize = videoData.length;
            
            uploadVO.setVideo(BASE_URL + "/static/videos/" + videoUuid);
            uploadVO.setVideoDuration(duration);
            uploadVO.setVideoSize((int) fileSize);
            uploadVO.setStatus(0);
        } catch (IOException e) {
            return Result.error("视频保存失败: " + e.getMessage());
        }
        Video newVideo = new Video();
        JsonUtil.copyToTargetObject(uploadVO, newVideo);
        newVideo.setUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        newVideo.setCreateTime(now);
        newVideo.setUpdateTime(now);
        videoMapper.insert(newVideo);
        return Result.success(uploadVO);
    }
    
    private String getSafeExtension(String filename, String defaultExt) {
        if (filename == null) return defaultExt;
        int lastDot = filename.lastIndexOf(".");
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot);
        }
        return defaultExt;
    }
    
    private int getVideoDuration(File videoFile) {
        try (RandomAccessFile raf = new RandomAccessFile(videoFile, "r")) {
            return parseMP4Duration(raf);
        } catch (Exception e) {
            System.err.println("获取视频时长失败: " + e.getMessage());
            return 0;
        }
    }
    
    private int parseMP4Duration(RandomAccessFile raf) throws IOException {
        long fileSize = raf.length();
        byte[] buffer = new byte[8];
        
        long pos = 0;
        while (pos < fileSize - 8) {
            raf.seek(pos);
            raf.readFully(buffer, 0, 8);
            
            int boxSize = ((buffer[0] & 0xFF) << 24) | ((buffer[1] & 0xFF) << 16) | 
                         ((buffer[2] & 0xFF) << 8) | (buffer[3] & 0xFF);
            
            String boxType = new String(buffer, 4, 4);
            
            if ("mvhd".equals(boxType)) {
                raf.skipBytes(4);
                int version = raf.readByte() & 0xFF;
                raf.skipBytes(3);
                
                int timescale;
                long duration;
                
                if (version == 0) {
                    raf.skipBytes(8);
                    timescale = raf.readInt();
                    duration = raf.readInt() & 0xFFFFFFFFL;
                } else {
                    raf.skipBytes(12);
                    timescale = raf.readInt();
                    duration = raf.readLong();
                }
                
                return timescale > 0 ? (int) (duration / timescale) : 0;
            }
            
            if (boxSize > 0) {
                pos += boxSize;
            } else {
                break;
            }
        }
        
        return 0;
    }
}
