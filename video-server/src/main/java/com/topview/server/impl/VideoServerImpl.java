package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.entity.User;
import com.topview.entity.Video;
import com.topview.mapper.CollectionMapper;
import com.topview.mapper.CommentMapper;
import com.topview.mapper.UserMapper;
import com.topview.mapper.VideoMapper;
import com.topview.message.CacheRebuildMessage;
import com.topview.model.FilePart;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.VideoServer;
import com.topview.util.JsonUtil;
import com.topview.utils.RedisKeyUtil;
import com.topview.utils.FileUtil;
import com.topview.vo.UploadVO;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.redisson.api.*;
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
    private CommentMapper commentMapper;
    @Autowired
    private CollectionMapper collectionMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheRebuildService cacheRebuildService;
    @Autowired
    private RTopic cacheRebuildTopic;

    @Override
    public Result<UploadVO> upload(ParseResult parse) {
        if (parse == null) {
            return Result.error("请求数据为空");
        }

        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Map<String, String> fields = parse.getFields();
        Map<String, FilePart> files = parse.getFiles();
        UploadVO uploadVO = new UploadVO();
        String videoName = fields.get("video_name");
        if (videoName == null) {
            return Result.error("请上传视频名字");
        }
        uploadVO.setVideoName(videoName);

        // 处理封面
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
                    uploadVO.setVideoCover(BASE_URL + "/uploads/image/" + coverUuid);
                } catch (IOException e) {
                    logger.error("封面保存失败", e);
                    return Result.error("封面保存失败: " + e.getMessage());
                }
            }
        }

        // 处理视频文件
        FilePart video = files.get("video");
        if (video == null) {
            return Result.error("请传过来视频文件");
        }
        if(video.getContentType() == null || !video.getContentType().startsWith("video")) {
            return Result.error("请传过来合适格式的文件");
        }
        byte[] videoData = video.getData();
        if(videoData == null || videoData.length == 0) {
            return Result.error("文件不存在");
        }
        String videoExt = getSafeExtension(video.getFilename(), ".mp4");
        String videoUuid = UUID.nameUUIDFromBytes(videoData) + videoExt;
        try {
            FileUtil.write(videoData, VIDEO_PATH, videoUuid);

            File videoFile = new File(VIDEO_PATH + videoUuid);
            int duration = getVideoDuration(videoFile);
            long fileSize = videoData.length;

            uploadVO.setVideo(BASE_URL + "/uploads/video/" + videoUuid);
            uploadVO.setVideoDuration(duration);
            uploadVO.setVideoSize((int) fileSize);
            uploadVO.setStatus(0);
        } catch (IOException e) {
            logger.error("视频保存失败", e);
            return Result.error("视频保存失败: " + e.getMessage());
        }

        Video newVideo = new Video();
        JsonUtil.copyToTargetObject(uploadVO, newVideo);
        newVideo.setUserId(userId);
        queryUserInfo(newVideo);
        LocalDateTime now = LocalDateTime.now();
        newVideo.setCreateTime(now);
        newVideo.setUpdateTime(now);
        videoMapper.insert(newVideo);
        logger.info("视频上传成功, 视频ID: {}", newVideo.getId());
        return Result.success(uploadVO);
    }

    /**
     * 查询视频表中的user信息
     * @param video
     */
    public void queryUserInfo(Video video){
        User user = userMapper.getById(video.getUserId());
        video.setUsername(user.getUsername());
        video.setUserImage(user.getImage());
    }


    @Override
    public Result<PageResult<Video>> queryListVideo(Integer page, Integer size, String sort) {
        Long userId = BaseContext.getCurrentId();
        if(userId == null) {
            return Result.error("请先完成登陆");
        }

        long groupId = getGroupId(userId);
        String zSetKey = RedisKeyUtil.videoListKey(groupId, sort);

        int start = (page - 1) * size;
        int end = start + size - 1;

        RScoredSortedSet<String> scoredSortedSet = redissonClient.getScoredSortedSet(zSetKey);
        Collection<String> idsCollection = scoredSortedSet.valueRangeReversed(start, end);

        RMap<String, Video> map = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        if(map == null || map.isEmpty()){
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(groupId, sort));
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
            return Result.success(new PageResult<>());
        }

        // 按 ZSet 排序顺序获取视频
        List<Video> videos = new ArrayList<>();
        if (idsCollection != null && !idsCollection.isEmpty()) {
            for (String id : idsCollection) {
                Video video = map.get(id);
                if (video != null) {
                    videos.add(video);
                }
            }
        } else {
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(groupId, sort));
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
        }

        // 缓存不足时从数据库补查
        if (videos.size() < size) {
            Set<String> existingIds = new LinkedHashSet<>(videos.stream().map(v -> String.valueOf(v.getId())).toList());
            int gapCount = size - videos.size();
            List<Video> gapVideos = cacheRebuildService.fillGaps(existingIds, gapCount, sort);
            for (Video v : gapVideos) {
                double score = resolveScore(v, sort, 0);
                scoredSortedSet.add(score, String.valueOf(v.getId()));
                videos.add(v);
            }
        }

        if (userId != null && !videos.isEmpty()) {
            RSet<String> userCollectSet = redissonClient.getSet(RedisKeyUtil.videoCollectKey(userId));
            for (Video v : videos) {
                RSet<String> likeSet = redissonClient.getSet(RedisKeyUtil.videoLikeKey(v.getId()));
                v.setIsLike(likeSet.contains(String.valueOf(userId)));
                v.setIsCollected(userCollectSet.contains(String.valueOf(v.getId())));
            }
        }

        return Result.success(new PageResult<>(map.size(), videos));
    }

    /**
     * 记录用户的视频浏览情况
     * @param userId
     * @param videoId
     */
    public void addToExcludeSet(long userId, long videoId){
        long groupId = getGroupId(userId);
        String excludeKey = RedisKeyUtil.excludeVideoKey(groupId);
        RSet<String> set = redissonClient.getSet(excludeKey);
        set.expire(Duration.of(RedisConstant.EXCLUDE_VIDEO_TTL, ChronoUnit.HOURS));
        set.add(String.valueOf(videoId));
    }

    public void addToWatchHistory(long userId, long videoId){
        String historyKey = RedisKeyUtil.watchHistoryKey(userId);
        RScoredSortedSet<String> sortedSet = redissonClient.getScoredSortedSet(historyKey);
        sortedSet.add(System.currentTimeMillis(), String.valueOf(videoId));
        sortedSet.expire(Duration.of(RedisConstant.WATCH_HISTORY_TTL, ChronoUnit.HOURS));
    }

    @Override
    public Result<Video> queryVideo(long videoId) {
        Long userId = BaseContext.getCurrentId();
        if(userId != null){
            addToExcludeSet(userId, videoId);
            addToWatchHistory(userId, videoId);
        }
        RMap<String, Video> map = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        Video video = map.get(String.valueOf(videoId));
        if(video == null){
            video = videoMapper.getById(videoId);
            if(video == null) return Result.error("视频不存在");
            map.put(String.valueOf(videoId), video);
        }

        if (userId != null) {
            RSet<String> likeSet = redissonClient.getSet(RedisKeyUtil.videoLikeKey(videoId));
            video.setIsLike(likeSet.contains(String.valueOf(userId)));

            RSet<String> collectSet = redissonClient.getSet(RedisKeyUtil.videoCollectKey(userId));
            video.setIsCollected(collectSet.contains(String.valueOf(videoId)));
        }

        updatePlayCount(videoId);
        return Result.success(video);
    }

    /**
     * 更新播放量，思路是使用redis统计，然后定时同步到数据库
     */
    public void updatePlayCount(long videoId){
        RMap<Long, Integer> map = redissonClient.getMap(RedisKeyUtil.playCountKey());
        map.put(videoId, map.getOrDefault(videoId, 0) + 1);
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

        //同一事务内删除视频、评论、收藏，任一失败则整体回滚
        videoMapper.deleteVideoWithCascade(videoId);

        if (video.getStatus() == 1) {
            cacheRebuildService.removeFromDetailHash(videoId);
        }

        // 清理点赞 Redis Set
        String likeSetKey = RedisKeyUtil.videoLikeKey(videoId);
        RSet<String> likeSet = redissonClient.getSet(likeSetKey);
        likeSet.delete();

        //删除文件
        String videoFilename = extractFilenameFromUrl(video.getVideo());
        if (videoFilename != null) {
            FileUtil.delete(VIDEO_PATH + videoFilename);
        }
        String coverFilename = extractFilenameFromUrl(video.getVideoCover());
        if (coverFilename != null) {
            FileUtil.delete(IMAGE_PATH + coverFilename);
        }

        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "latest"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "hot"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "like"));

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
        String newCoverUrl = null;
        String newCoverFilename = null;
        String oldCoverFilename = null;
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
                newCoverFilename = UUID.nameUUIDFromBytes(newCover.getData()) + coverExt;
                newCoverUrl = BASE_URL + "/uploads/image/" + newCoverFilename;
                oldCoverFilename = extractFilenameFromUrl(existingVideo.getVideoCover());
                hasUpdate = true;
            }
        }

        updateVideo.setUpdateTime(LocalDateTime.now());

        if (!hasUpdate) {
            return Result.success(existingVideo);
        }

        //先更新数据库，成功后再处理文件
        videoMapper.updateVideoWithCascade(updateVideo);

        if (newCoverFilename != null) {
            try {
                FilePart newCover = parseResult.getFiles().get("video_cover");
                updateVideo.setVideoCover(newCoverUrl);
                FileUtil.write(newCover.getData(), IMAGE_PATH, newCoverFilename);
                if (oldCoverFilename != null) {
                    FileUtil.delete(IMAGE_PATH + oldCoverFilename);
                }
            } catch (IOException e) {
                logger.error("新封面保存失败，数据库已更新", e);
                return Result.error("新封面保存失败: " + e.getMessage());
            }
        }

        Video updatedVideo = videoMapper.getById(videoId);

        if (existingVideo.getStatus() == 1) {
            cacheRebuildService.updateDetailHashEntry(updatedVideo);
        }

        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "latest"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "hot"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "like"));

        return Result.success(updatedVideo);
    }

    @Override
    public Result<List<Video>> getRecommends(Long userId, int page, int size) {
        logger.info("收到查询推荐视频请求， page: {}, size: {}", page, size);
        if(userId == null) return Result.error("请先登录");
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        int offset = (page - 1) * size;

        //构建key
        long groupId = getGroupId(userId);
        String excludeKey = RedisKeyUtil.excludeVideoKey(groupId);
        String ZSetKey = RedisKeyUtil.videoListKey(groupId, "latest");

        //获取用户最近看过或者收藏过的视频
        RSet<String> set = redissonClient.getSet(excludeKey);
        Set<String> videoIds = set.readAll();
        List<String> excludeIds = new ArrayList<>(videoIds);

        //没有就查询数据库中用户的收藏视频
        if(excludeIds.isEmpty()){
            //降级方案
            List<String> collectedIds = collectionMapper.listCollectedVideoIds(userId).stream().map(String::valueOf).toList();
            if (collectedIds != null && !collectedIds.isEmpty()) {
                excludeIds.addAll(collectedIds);
            }
        }

        //查询分组缓存中的视频id，按照时间顺序查
        RScoredSortedSet<String> scoredSortedSet = redissonClient.getScoredSortedSet(ZSetKey);
        Collection<String> idsCollection = scoredSortedSet.valueRangeReversed(offset, offset + 2 * size - 1);
        Set<String> ids = idsCollection == null ? new HashSet<>() : new HashSet<>(idsCollection);

        //查的不够就通知重建排序缓存
        if(ids.size() < size){
            cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(groupId, "latest"));
        }

        //过滤看过的
        Set<String> finallyIds = ids.stream().filter(id -> !excludeIds.contains(id)).collect(Collectors.toCollection(LinkedHashSet::new));
        if(finallyIds.isEmpty()){
            return Result.success(new ArrayList<>());
        }

        //从detail中查视频信息（按 ZSet 顺序获取）
        RMap<String, Video> map = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        List<Video> videos = new ArrayList<>();
        for (String id : finallyIds) {
            Video video = map.get(id);
            if (video != null) {
                videos.add(video);
            }
        }

        //依然不足就从数据库查
        if(videos.size() < finallyIds.size()){
            cacheRebuildTopic.publish(CacheRebuildMessage.detailHash());
            List<Long> excludeLongIds = excludeIds.stream().map(Long::parseLong).toList();
            videos.addAll(videoMapper.listForRecommend(excludeLongIds, offset, size));
        }
        logger.info("查询推荐视频成功，返回视频条数: {}", videos.size());
        return Result.success(videos);
    }

    @Override
    public Result<PageResult<Video>> listMyVideos(int page, int size) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Long total = videoMapper.countByUserId(userId);
        if (total == null) total = 0L;

        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult<>(0, new ArrayList<>()));
        }

        List<Video> videos = videoMapper.listByUserId(userId, fromIndex, size);
        if (videos == null) videos = new ArrayList<>();

        return Result.success(new PageResult<>(total, videos));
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
        String groupKey = RedisKeyUtil.userGroupKey(userId);
        RBucket<Long> groupBucket = redissonClient.getBucket(groupKey);
        Long cachedGroup = groupBucket.get();
        if(cachedGroup != null){
            return cachedGroup;
        }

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
            logger.warn("获取视频时长失败: {}", e.getMessage());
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
