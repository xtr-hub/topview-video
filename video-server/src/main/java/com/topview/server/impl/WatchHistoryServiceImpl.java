package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.WatchHistoryService;
import com.topview.utils.RedisKeyUtil;
import org.redisson.api.RMap;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class WatchHistoryServiceImpl implements WatchHistoryService {

    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private VideoMapper videoMapper;

    @Override
    public Result addToHistory(Long videoId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        String historyKey = RedisKeyUtil.watchHistoryKey(userId);
        RScoredSortedSet<String> sortedSet = redissonClient.getScoredSortedSet(historyKey);
        sortedSet.add(System.currentTimeMillis(), String.valueOf(videoId));

        return Result.success();
    }

    @Override
    public Result<PageResult<Video>> listHistory(int page, int size) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        String historyKey = RedisKeyUtil.watchHistoryKey(userId);
        RScoredSortedSet<String> sortedSet = redissonClient.getScoredSortedSet(historyKey);
        long total = sortedSet.size();

        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult<>(0, new ArrayList<>()));
        }

        List<Video> videos = new ArrayList<>();
        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);

        // Use reverseRangeByIndex to get elements from newest to oldest
        java.util.Collection<String> videoIds = sortedSet.valueRangeReversed(fromIndex, fromIndex + size - 1);
        for (String videoIdStr : videoIds) {
            Video v = detailMap.get(videoIdStr);
            if (v == null) {
                v = videoMapper.getById(Long.parseLong(videoIdStr));
            }
            if (v != null) {
                videos.add(v);
            }
        }

        return Result.success(new PageResult<>(total, videos));
    }
}
