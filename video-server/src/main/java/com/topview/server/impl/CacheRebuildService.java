package com.topview.server.impl;

import com.topview.constant.RedisConstant;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 缓存重建核心服务。
 * 不由 @Service 扫描，由 AsyncConfig 手动创建并注入依赖。
 */
public class CacheRebuildService {

    private static final Logger logger = LoggerFactory.getLogger(CacheRebuildService.class);

    private RedissonClient redissonClient;
    private VideoMapper videoMapper;
    private ThreadPoolExecutor executor;

    public void setRedissonClient(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    public void setVideoMapper(VideoMapper videoMapper) {
        this.videoMapper = videoMapper;
    }

    public void setExecutor(ThreadPoolExecutor executor) {
        this.executor = executor;
    }

    /**
     * 异步入口：提交到线程池重建排序缓存。
     */
    public void triggerRebuildSortCacheAsync(long groupId, String sort) {
        executor.submit(() -> rebuildSortCache(groupId, sort));
    }

    /**
     * 异步入口：提交到线程池重建详情缓存。
     */
    public void triggerRebuildDetailHashAsync() {
        executor.submit(this::rebuildDetailHashCache);
    }

    /**
     * 重建排序缓存（在线程池中执行）。
     */
    public void rebuildSortCache(long groupId, String sort) {
        String lockKey = RedisConstant.CACHE_REBUILD_LOCK + "sort:" + groupId + ":" + sort;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(0, RedisConstant.CACHE_REBUILD_LOCK_TTL, java.util.concurrent.TimeUnit.SECONDS)) {
                logger.info("排序缓存重建被跳过(其他实例正在重建): groupId={}, sort={}", groupId, sort);
                return;
            }
            logger.info("开始重建排序缓存: groupId={}, sort={}", groupId, sort);

            List<Video> videos = videoMapper.listAllPublishedBySort(sort);

            String zSetKey = RedisConstant.VIDEO_LIST + groupId + ":" + RedisConstant.SORT + sort;
            RScoredSortedSet<String> zset = redissonClient.getScoredSortedSet(zSetKey);
            zset.clear();

            for (int i = 0; i < videos.size(); i++) {
                Video v = videos.get(i);
                double score = resolveScore(v, sort, i);
                zset.add(score, String.valueOf(v.getId()));
            }
            logger.info("排序缓存重建完成: groupId={}, sort={}, count={}", groupId, sort, videos.size());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("排序缓存重建被中断", e);
        } catch (Exception e) {
            logger.error("排序缓存重建失败: groupId={}, sort={}", groupId, sort, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 重建详情缓存（在线程池中执行）。
     */
    public void rebuildDetailHashCache() {
        String lockKey = RedisConstant.CACHE_REBUILD_LOCK + "detail:hash";
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(0, RedisConstant.CACHE_REBUILD_LOCK_TTL, java.util.concurrent.TimeUnit.SECONDS)) {
                logger.info("详情缓存重建被跳过(其他实例正在重建)");
                return;
            }
            logger.info("开始重建详情缓存");

            List<Video> videos = videoMapper.listAllPublished();

            RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
            detailMap.clear();

            for (Video v : videos) {
                detailMap.put(String.valueOf(v.getId()), v);
            }
            logger.info("详情缓存重建完成: count={}", videos.size());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("详情缓存重建被中断", e);
        } catch (Exception e) {
            logger.error("详情缓存重建失败", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 同步补足缺失视频（在请求线程内执行）。
     */
    public List<Video> fillGaps(Set<String> existingIds, int neededCount, String sort) {
        logger.info("开始同步补足缺失视频: 已有ID={}, 需要补足={}", existingIds != null ? existingIds.size() : 0, neededCount);
        if (existingIds == null || existingIds.isEmpty() || neededCount <= 0) {
            logger.debug("无需补足: existingIds={}, neededCount={}", existingIds, neededCount);
            return Collections.emptyList();
        }
        List<Long> idList = existingIds.stream().map(Long::parseLong).toList();
        logger.debug("查询未包含ID: {}, sort={}, limit={}", idList, sort, neededCount);
        List<Video> result = videoMapper.listVideosNotIn(idList, sort, neededCount);
        logger.info("同步补足完成, 返回: {}条", result != null ? result.size() : 0);
        return result;
    }

    /**
     * 直接从详情 Hash 中移除指定视频条目。
     */
    public void removeFromDetailHash(Long videoId) {
        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        detailMap.remove(String.valueOf(videoId));
        logger.info("已从详情 Hash 移除视频: {}", videoId);
    }

    /**
     * 直接更新详情 Hash 中的视频条目。
     */
    public void updateDetailHashEntry(Video video) {
        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        detailMap.fastPut(String.valueOf(video.getId()), video);
        logger.info("已更新详情 Hash 中的视频: {}", video.getId());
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
}
