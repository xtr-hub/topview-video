package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.config.RedissonConfig;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.message.CacheRebuildMessage;
import com.topview.model.FilePart;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.VideoServer;
import com.topview.service.CacheRebuildService;
import com.topview.util.JsonUtil;
import com.topview.utils.FileUtil;
import com.topview.vo.UploadVO;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RBucket;
import org.redisson.api.RList;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.redisson.client.RedisClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class VideoServerImpl implements VideoServer {
    
    private static final Logger logger = LoggerFactory.getLogger(VideoServerImpl.class);

    public static final String BASE_URL = "http://localhost:8086";
    public static final String IMAGE_PATH = "uploads/image/";
    public static final String VIDEO_PATH = "uploads/video/";
    @Autowired
    private VideoMapper videoMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheRebuildService cacheRebuildService;
    @Autowired
    private RTopic cacheRebuildTopic;

    @Override
    public Result<UploadVO> upload(ParseResult parse) {
        if (parse == null) {
            logger.error("ParseResult参数为空");
            return Result.error("请求数据为空");
        }
        
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            logger.warn("未获取到当前用户ID");
            return Result.error("请先登录");
        }
        
        logger.info("开始处理视频上传，用户ID: {}", userId);
        Map<String, String> fields = parse.getFields();
        Map<String, FilePart> files = parse.getFiles();
        UploadVO uploadVO = new UploadVO();
        String videoName = fields.get("video_name");
        if (videoName == null) {
            logger.warn("视频名字为空");
            return Result.error("请上传视频名字");
        }
        uploadVO.setVideoName(videoName);
        logger.debug("视频名称: {}", videoName);
        FilePart videoCover = files.get("video_cover");
        if (videoCover != null) {
            byte[] coverData = videoCover.getData();
            if (coverData != null && coverData.length > 0) {
                if (videoCover.getContentType() == null || !videoCover.getContentType().startsWith("image")) {
                    logger.warn("视频封面不是图片格式");
                    return Result.error("传过来的视频封面不是图片");
                }
                String coverExt = getSafeExtension(videoCover.getFilename(), ".jpg");
                String coverUuid = UUID.nameUUIDFromBytes(coverData) + coverExt;
                try {
                    FileUtil.write(coverData, IMAGE_PATH, coverUuid);
                    uploadVO.setVideoCover(BASE_URL + "/uploads/image/" + coverUuid);
                    logger.debug("视频封面保存成功: {}", coverUuid);
                } catch (IOException e) {
                    logger.error("封面保存失败", e);
                    return Result.error("封面保存失败: " + e.getMessage());
                }
            }
        }
        FilePart video = files.get("video");
        if (video == null) {
            logger.warn("未传过来视频文件");
            return Result.error("请传过来视频文件");
        }
        if(video.getContentType() == null || !video.getContentType().startsWith("video")) {
            logger.warn("文件格式不正确: {}", video.getContentType());
            return Result.error("请传过来合适格式的文件");
        }
        byte[] videoData = video.getData();
        if(videoData == null || videoData.length == 0) {
            logger.warn("视频文件为空");
            return Result.error("文件不存在");
        }
        String videoExt = getSafeExtension(video.getFilename(), ".mp4");
        String videoUuid = UUID.nameUUIDFromBytes(videoData) + videoExt;
        try {
            FileUtil.write(videoData, VIDEO_PATH, videoUuid);
            logger.debug("视频文件保存成功: {}", videoUuid);
            
            File videoFile = new File(VIDEO_PATH + videoUuid);
            int duration = getVideoDuration(videoFile);
            long fileSize = videoData.length;
            
            uploadVO.setVideo(BASE_URL + "/uploads/video/" + videoUuid);
            uploadVO.setVideoDuration(duration);
            uploadVO.setVideoSize((int) fileSize);
            uploadVO.setStatus(0);
            logger.debug("视频信息提取完成，时长: {}秒，大小: {}字节", duration, fileSize);
        } catch (IOException e) {
            logger.error("视频保存失败", e);
            return Result.error("视频保存失败: " + e.getMessage());
        }
        Video newVideo = new Video();
        JsonUtil.copyToTargetObject(uploadVO, newVideo);
        newVideo.setUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        newVideo.setCreateTime(now);
        newVideo.setUpdateTime(now);
        logger.debug("准备插入数据库");
        videoMapper.insert(newVideo);
        logger.info("视频上传成功，视频ID: {}", newVideo.getId());
        return Result.success(uploadVO);
    }

    @Override
    public Result<PageResult<Video>> queryListVideo(Integer page, Integer size, String sort) {
        Long userId = BaseContext.getCurrentId();
        if(userId == null) return Result.error("请先完成登陆");

        long groupId = getGroupId(userId);
        String zSetKey = RedisConstant.VIDEO_LIST + groupId + ":" + RedisConstant.SORT + sort;
        RScoredSortedSet<String> scoredSortedSet = redissonClient.getScoredSortedSet(zSetKey);

        int start = (page - 1) * size;
        int end = start + size - 1;
        Set<String> ids = (Set<String>)scoredSortedSet.valueRangeReversed(start, end);

        if(ids == null || ids.isEmpty()){
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(groupId, sort));
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
            return Result.success(new PageResult<>());
        }

        List<Video> videos = new ArrayList<>();

        if(ids.size() < size){
            List<Video> gapVideos = cacheRebuildService.fillGaps(ids, size - ids.size(), sort);
            for(Video v : gapVideos){
                double score = resolveScore(v, sort, 0);
                scoredSortedSet.add(score, String.valueOf(v.getId()));
            }
            videos.addAll(gapVideos);
        }

        RMap<String, Video> map = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        if(map == null || map.isEmpty()){
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
            return Result.success(new PageResult<>());
        }

        Map<String, Video> cacheIds = map.getAll(ids);
        videos.addAll(cacheIds.values().stream().toList());

        if(videos.size() < ids.size()){
            logger.warn("视频缓存不足触发缓存重建");
            List<Long> missIds = ids.stream().filter(id -> !cacheIds.containsKey(id)).map(Long::parseLong).toList();
            List<Video> missVideos = videoMapper.listByIds(missIds);
            videos.addAll(missVideos);
        }

        return Result.success(new PageResult<>(map.size(), videos));
    }


    /**
     * 获取用户分组ID：先从 Redis 查，没有则返回默认分组并发消息触发异步计算。
     */
    private long getGroupId(Long userId){
        String groupKey = RedisConstant.USER_GROUP + userId;
        RBucket<Long> groupBucket = redissonClient.getBucket(groupKey);
        Long cachedGroup = groupBucket.get();
        if(cachedGroup != null){
            return cachedGroup;
        }

        logger.info("用户 {} 无分组缓存，使用默认分组 {}，触发异步计算", userId, RedisConstant.DEFAULT_GROUP_ID);
        cacheRebuildTopic.publish(CacheRebuildMessage.groupCompute(userId));
        groupBucket.set(RedisConstant.DEFAULT_GROUP_ID, RedisConstant.USER_GROUP_TTL, TimeUnit.HOURS);
        return RedisConstant.DEFAULT_GROUP_ID;
    }

    private double resolveScore(Video v, String sort, int index) {
        return switch (sort) {
            case "hot"  -> v.getPlayCount() != null ? v.getPlayCount().doubleValue() : 0;
            case "like" -> v.getLikedCount() != null ? v.getLikedCount().doubleValue() : 0;
            default     -> v.getCreateTime() != null
                    ? (double) v.getCreateTime().toEpochSecond(ZoneOffset.ofHours(8))
                    : (double) index;
        };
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
            logger.warn("获取视频时长失败", e);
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
