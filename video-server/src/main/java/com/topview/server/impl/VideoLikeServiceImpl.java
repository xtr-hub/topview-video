package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.result.Result;
import com.topview.server.VideoLikeService;
import com.topview.utils.RedisKeyUtil;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class VideoLikeServiceImpl implements VideoLikeService {

    @Autowired
    private VideoMapper videoMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheRebuildService cacheRebuildService;

    @Override
    public Result like(Long videoId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        String likeSetKey = RedisKeyUtil.videoLikeKey(videoId);
        RSet<String> likeSet = redissonClient.getSet(likeSetKey);

        //点赞，这里要做保险
        if (!likeSet.contains(String.valueOf(userId))) {
            likeSet.add(String.valueOf(userId));
            videoMapper.incrementLikedCount(videoId);
        }

        //这里要注意联动更新缓存
        Video updatedVideo = videoMapper.getById(videoId);
        cacheRebuildService.updateDetailHashEntry(updatedVideo);
        cacheRebuildService.updateVideoSortScore(videoId, updatedVideo);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("is_liked", true);
        data.put("liked_count", updatedVideo.getLikedCount());
        return Result.success(data);
    }

    @Override
    public Result cancelLike(Long videoId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        String likeSetKey = RedisKeyUtil.videoLikeKey(videoId);
        RSet<String> likeSet = redissonClient.getSet(likeSetKey);

        if (likeSet.contains(String.valueOf(userId))) {
            likeSet.remove(String.valueOf(userId));
            videoMapper.decrementLikedCount(videoId);
        }

        Video updatedVideo = videoMapper.getById(videoId);
        cacheRebuildService.updateDetailHashEntry(updatedVideo);
        cacheRebuildService.updateVideoSortScore(videoId, updatedVideo);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("is_liked", false);
        data.put("liked_count", updatedVideo.getLikedCount());
        return Result.success(data);
    }
}
