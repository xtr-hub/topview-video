package com.topview.server.impl;

import com.topview.constant.RedisConstant;
import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Collection;
import com.topview.entity.Video;
import com.topview.mapper.CollectionMapper;
import com.topview.mapper.VideoMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.VideoCollectionService;
import com.topview.utils.RedisKeyUtil;
import org.redisson.api.RMap;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class VideoCollectionServiceImpl implements VideoCollectionService {

    @Autowired
    private VideoMapper videoMapper;
    @Autowired
    private CollectionMapper collectionMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheRebuildService cacheRebuildService;

    @Override
    public Result collect(Long videoId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        if (collectionMapper.countByUserId(userId) > 0) {
            List<Long> collectedIds = collectionMapper.listCollectedVideoIds(userId);
            if (collectedIds != null && collectedIds.contains(videoId)) {
                return Result.success();
            }
        }

        Collection col = new Collection();
        col.setVideoId(videoId);
        col.setUserId(userId);
        collectionMapper.insert(col);

        String collectSetKey = RedisKeyUtil.videoCollectKey(userId);
        RSet<String> collectSet = redissonClient.getSet(collectSetKey);
        collectSet.add(String.valueOf(videoId));

        videoMapper.incrementCollectionCount(videoId);

        Video updatedVideo = videoMapper.getById(videoId);
        cacheRebuildService.updateDetailHashEntry(updatedVideo);

        return Result.success();
    }

    @Override
    public Result cancelCollect(Long videoId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        collectionMapper.deleteByVideoIdAndUserId(videoId, userId);

        String collectSetKey = RedisKeyUtil.videoCollectKey(userId);
        RSet<String> collectSet = redissonClient.getSet(collectSetKey);
        collectSet.remove(String.valueOf(videoId));

        videoMapper.decrementCollectionCount(videoId);

        Video updatedVideo = videoMapper.getById(videoId);
        cacheRebuildService.updateDetailHashEntry(updatedVideo);

        return Result.success();
    }

    @Override
    public Result<PageResult> listFavorites(int page, int size) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        List<Long> videoIds = collectionMapper.listCollectedVideoIds(userId);
        if (videoIds == null || videoIds.isEmpty()) {
            return Result.success(new PageResult(0, new ArrayList<>()));
        }

        long total = videoIds.size();
        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult(total, new ArrayList<>()));
        }
        int toIndex = Math.min(fromIndex + size, (int) total);
        List<Long> pageIds = videoIds.subList(fromIndex, toIndex);

        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        List<Video> videos = new ArrayList<>();
        for (Long vid : pageIds) {
            Video v = detailMap.get(String.valueOf(vid));
            if (v != null) {
                videos.add(v);
            } else {
                v = videoMapper.getById(vid);
                if (v != null) {
                    videos.add(v);
                }
            }
        }

        return Result.success(new PageResult(total, videos));
    }
}
