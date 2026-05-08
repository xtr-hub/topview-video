package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.entity.User;
import com.topview.entity.Video;
import com.topview.mapper.UserMapper;
import com.topview.mapper.VideoMapper;
import com.topview.message.CacheRebuildMessage;
import com.topview.model.FilePart;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.VideoServer;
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
import org.redisson.api.RMap;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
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
    private UserMapper userMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheRebuildService cacheRebuildService;
    @Autowired
    private RTopic cacheRebuildTopic;

    @Override
    public Result<UploadVO> upload(ParseResult parse) {
        logger.info("开始视频上传");
        if (parse == null) {
            logger.error("ParseResult参数为空");
            return Result.error("请求数据为空");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            logger.warn("上传失败: 未获取到当前用户ID");
            return Result.error("请先登录");
        }

        logger.info("上传用户ID: {}", userId);
        Map<String, String> fields = parse.getFields();
        Map<String, FilePart> files = parse.getFiles();
        UploadVO uploadVO = new UploadVO();
        String videoName = fields.get("video_name");
        if (videoName == null) {
            logger.warn("上传失败: 视频名字为空");
            return Result.error("请上传视频名字");
        }
        uploadVO.setVideoName(videoName);
        logger.debug("视频名称: {}", videoName);

        // 处理封面
        logger.info("开始处理视频封面");
        FilePart videoCover = files.get("video_cover");
        if (videoCover != null) {
            byte[] coverData = videoCover.getData();
            if (coverData != null && coverData.length > 0) {
                if (videoCover.getContentType() == null || !videoCover.getContentType().startsWith("image")) {
                    logger.warn("上传失败: 视频封面不是图片格式, contentType={}", videoCover.getContentType());
                    return Result.error("传过来的视频封面不是图片");
                }
                String coverExt = getSafeExtension(videoCover.getFilename(), ".jpg");
                String coverUuid = UUID.nameUUIDFromBytes(coverData) + coverExt;
                try {
                    FileUtil.write(coverData, IMAGE_PATH, coverUuid);
                    uploadVO.setVideoCover(BASE_URL + "/uploads/image/" + coverUuid);
                    logger.info("视频封面保存成功: uuid={}", coverUuid);
                } catch (IOException e) {
                    logger.error("封面保存失败", e);
                    return Result.error("封面保存失败: " + e.getMessage());
                }
            } else {
                logger.debug("封面数据为空，跳过");
            }
        } else {
            logger.debug("未传封面，跳过");
        }

        // 处理视频文件
        logger.info("开始处理视频文件");
        FilePart video = files.get("video");
        if (video == null) {
            logger.warn("上传失败: 未传过来视频文件");
            return Result.error("请传过来视频文件");
        }
        if(video.getContentType() == null || !video.getContentType().startsWith("video")) {
            logger.warn("上传失败: 文件格式不正确, contentType={}", video.getContentType());
            return Result.error("请传过来合适格式的文件");
        }
        byte[] videoData = video.getData();
        if(videoData == null || videoData.length == 0) {
            logger.warn("上传失败: 视频文件为空");
            return Result.error("文件不存在");
        }
        String videoExt = getSafeExtension(video.getFilename(), ".mp4");
        String videoUuid = UUID.nameUUIDFromBytes(videoData) + videoExt;
        try {
            FileUtil.write(videoData, VIDEO_PATH, videoUuid);
            logger.info("视频文件保存成功: uuid={}", videoUuid);

            File videoFile = new File(VIDEO_PATH + videoUuid);
            int duration = getVideoDuration(videoFile);
            long fileSize = videoData.length;

            uploadVO.setVideo(BASE_URL + "/uploads/video/" + videoUuid);
            uploadVO.setVideoDuration(duration);
            uploadVO.setVideoSize((int) fileSize);
            uploadVO.setStatus(0);
            logger.info("视频信息提取完成: 时长={}秒, 大小={}字节, 状态=审核中", duration, fileSize);
        } catch (IOException e) {
            logger.error("视频保存失败", e);
            return Result.error("视频保存失败: " + e.getMessage());
        }

        // 保存数据库
        logger.info("准备保存视频到数据库");
        Video newVideo = new Video();
        JsonUtil.copyToTargetObject(uploadVO, newVideo);
        newVideo.setUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        newVideo.setCreateTime(now);
        newVideo.setUpdateTime(now);
        videoMapper.insert(newVideo);
        logger.info("视频上传成功, 视频ID: {}", newVideo.getId());
        logger.info("视频上传完成");
        return Result.success(uploadVO);
    }

    @Override
    public Result<PageResult<Video>> queryListVideo(Integer page, Integer size, String sort) {
        logger.info("开始查询视频列表");
        logger.info("查询参数: page={}, size={}, sort={}", page, size, sort);

        Long userId = BaseContext.getCurrentId();
        if(userId == null) {
            logger.warn("查询失败: 未登录");
            return Result.error("请先完成登陆");
        }
        logger.info("当前用户ID: {}", userId);

        long groupId = getGroupId(userId);
        String zSetKey = RedisConstant.VIDEO_LIST + groupId + ":" + RedisConstant.SORT + sort;
        logger.info("查询分组: {}, 排序: {}", groupId, sort);
        logger.info("使用 ZSet: {}", zSetKey);

        int start = (page - 1) * size;
        int end = start + size - 1;
        logger.info("分页范围: start={}, end={}", start, end);

        RScoredSortedSet<String> scoredSortedSet = redissonClient.getScoredSortedSet(zSetKey);
        Collection<String> idsCollection = scoredSortedSet.valueRangeReversed(start, end);
        Set<String> ids = idsCollection == null ? new HashSet<>() : new HashSet<>(idsCollection);
        logger.info("ZSet 命中ID数: {}", ids.size());

        if(ids.isEmpty()){
            logger.warn("ZSet 为空，触发异步缓存重建");
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(groupId, sort));
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
            logger.info("已发送缓存重建消息: sort={}, detailHash");
            return Result.success(new PageResult<>());
        }

        List<Video> videos = new ArrayList<>();

        if(ids.size() < size){
            int gapCount = size - ids.size();
            logger.info("ZSet 数据不足(差{}条)，触发同步补足", gapCount);
            List<Video> gapVideos = cacheRebuildService.fillGaps(ids, gapCount, sort);
            logger.info("同步补足视频数: {}", gapVideos.size());
            for(Video v : gapVideos){
                double score = resolveScore(v, sort, 0);
                scoredSortedSet.add(score, String.valueOf(v.getId()));
            }
            videos.addAll(gapVideos);
        }

        RMap<String, Video> map = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        if(map == null || map.isEmpty()){
            logger.warn("详情 Hash 为空，触发异步缓存重建");
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
            return Result.success(new PageResult<>());
        }
        logger.info("详情 Hash 总记录数: {}", map.size());

        Map<String, Video> cacheIds = map.getAll(ids);
        logger.info("详情 Hash 命中数: {}", cacheIds.size());
        videos.addAll(cacheIds.values().stream().toList());

        if(videos.size() < ids.size()){
            List<Long> missIds = ids.stream().filter(id -> !cacheIds.containsKey(id)).map(Long::parseLong).toList();
            logger.warn("详情 Hash 未命中{}个ID: {}", missIds.size(), missIds);
            logger.info("降级查询数据库");
            List<Video> missVideos = videoMapper.listByIds(missIds);
            logger.info("数据库查询返回: {}条", missVideos.size());
            videos.addAll(missVideos);
        }

        logger.info("查询完成, 最终返回视频数: {}, 总数: {}", videos.size(), map.size());
        logger.info("查询视频列表完成");
        return Result.success(new PageResult<>(map.size(), videos));
    }

    @Override
    public Result<Video> queryVideo(long videoId) {
        RMap<String, Video> map = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        Video video = map.get(String.valueOf(videoId));
        if(video == null){
            //这里直接同步处理即可，重建缓存成本太高
            logger.info("视频详情缓存未命中，进行懒重建");
            video = videoMapper.getById(videoId);
            if(video == null) return Result.error("视频不存在");
            map.put(String.valueOf(videoId), video);
        }
        logger.info("视频详情缓存命中");
        return Result.success(video);
    }

    @Override
    public Result<Void> deleteVideo(long videoId) {
        Long currentUserId = BaseContext.getCurrentId();
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        User currentUser = userMapper.getById(currentUserId);
        if (!video.getUserId().equals(currentUserId) && (currentUser == null || currentUser.getRole() != 1)) {
            return Result.error("无权限删除");
        }

        if (video.getStatus() == 1) {
            cacheRebuildService.removeFromDetailHash(videoId);
        }

        videoMapper.deleteById(videoId);

        String videoFilename = extractFilenameFromUrl(video.getVideo());
        if (videoFilename != null) {
            FileUtil.delete(VIDEO_PATH + videoFilename);
        }
        String coverFilename = extractFilenameFromUrl(video.getVideoCover());
        if (coverFilename != null) {
            FileUtil.delete(IMAGE_PATH + coverFilename);
        }

        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "new"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "hot"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "like"));
        cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());

        return Result.success();
    }

    @Override
    public Result<Video> updateVideo(long videoId, String videoName, ParseResult parseResult) {
        Long currentUserId = BaseContext.getCurrentId();
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Video existingVideo = videoMapper.getById(videoId);
        if (existingVideo == null) {
            return Result.error("视频不存在");
        }

        User currentUser = userMapper.getById(currentUserId);
        if (!existingVideo.getUserId().equals(currentUserId) && (currentUser == null || currentUser.getRole() != 1)) {
            return Result.error("无权限修改");
        }

        Video updateVideo = new Video();
        updateVideo.setId(videoId);

        boolean hasUpdate = false;
        if (videoName != null && !videoName.isBlank()) {
            updateVideo.setVideoName(videoName);
            hasUpdate = true;
        }

        if (parseResult != null && parseResult.getFiles() != null) {
            FilePart newCover = parseResult.getFiles().get("video_cover");
            if (newCover != null && newCover.getData() != null && newCover.getData().length > 0) {
                if (newCover.getContentType() == null || !newCover.getContentType().startsWith("image")) {
                    return Result.error("封面文件格式不正确");
                }
                String coverExt = getSafeExtension(newCover.getFilename(), ".jpg");
                String coverUuid = UUID.nameUUIDFromBytes(newCover.getData()) + coverExt;
                try {
                    FileUtil.write(newCover.getData(), IMAGE_PATH, coverUuid);
                    String newCoverUrl = BASE_URL + "/uploads/image/" + coverUuid;
                    updateVideo.setVideoCover(newCoverUrl);
                    hasUpdate = true;

                    String oldCoverFilename = extractFilenameFromUrl(existingVideo.getVideoCover());
                    if (oldCoverFilename != null) {
                        FileUtil.delete(IMAGE_PATH + oldCoverFilename);
                    }
                } catch (IOException e) {
                    logger.error("封面保存失败", e);
                    return Result.error("封面保存失败: " + e.getMessage());
                }
            }
        }

        updateVideo.setUpdateTime(LocalDateTime.now());

        if (!hasUpdate) {
            return Result.success(existingVideo);
        }

        videoMapper.update(updateVideo);

        Video updatedVideo = videoMapper.getById(videoId);

        if (existingVideo.getStatus() == 1) {
            cacheRebuildService.updateDetailHashEntry(updatedVideo);
        } else {
            cacheRebuildService.removeFromDetailHash(videoId);
        }

        if (hasUpdate && updateVideo.getVideoName() != null) {
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "new"));
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "hot"));
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "like"));
        }

        return Result.success(updatedVideo);
    }

    private String extractFilenameFromUrl(String url) {
        if (url == null) return null;
        int lastSlash = url.lastIndexOf("/");
        if (lastSlash >= 0 && lastSlash < url.length() - 1) {
            return url.substring(lastSlash + 1);
        }
        return null;
    }


    /**
     * 获取用户分组ID：先从 Redis 查，没有则返回默认分组并发消息触发异步计算。
     */
    private long getGroupId(Long userId){
        String groupKey = RedisConstant.USER_GROUP + userId;
        RBucket<Long> groupBucket = redissonClient.getBucket(groupKey);
        Long cachedGroup = groupBucket.get();
        if(cachedGroup != null){
            logger.debug("用户分组缓存命中: userId={}, groupId={}", userId, cachedGroup);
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
