package com.topview.server.impl;

import com.topview.constant.RedisConstant;
import com.topview.core.DatabaseManager;
import com.topview.entity.User;
import com.topview.entity.Video;
import com.topview.mapper.UserMapper;
import com.topview.mapper.VideoMapper;
import com.topview.session.SqlSessionFactory;
import com.topview.utils.RedisKeyUtil;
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
    private SqlSessionFactory sqlSessionFactory;
    private ThreadPoolExecutor executor;

    public void setRedissonClient(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    public void setSqlSessionFactory(SqlSessionFactory factory) {
        this.sqlSessionFactory = factory;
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
        String lockKey = RedisKeyUtil.cacheRebuildLockKey("sort:" + groupId + ":" + sort);
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(0, RedisConstant.CACHE_REBUILD_SORT_LOCK_TTL, java.util.concurrent.TimeUnit.MINUTES)) {
                return;
            }

            List<Video> videos = DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
                VideoMapper mapper = session.getMapper(VideoMapper.class);
                return mapper.listAllPublishedBySort(sort);
            });

            String zSetKey = RedisKeyUtil.videoListKey(groupId, sort);
            RScoredSortedSet<String> zset = redissonClient.getScoredSortedSet(zSetKey);
            zset.clear();

            for (int i = 0; i < videos.size(); i++) {
                Video v = videos.get(i);
                double score = resolveScore(v, sort, i);
                zset.add(score, String.valueOf(v.getId()));
            }

            logger.info("排序缓存重建完成: groupId={}, sort={}, 共{}条记录", groupId, sort, videos.size());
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
        String lockKey = RedisKeyUtil.cacheRebuildLockKey("detail:hash");
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(0, RedisConstant.CACHE_REBUILD_SORT_LOCK_TTL, java.util.concurrent.TimeUnit.MINUTES)) {
                return;
            }

            logger.info("开始重建详情缓存");

            List<Video> videos = DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
                VideoMapper mapper = session.getMapper(VideoMapper.class);
                return mapper.listAllPublished();
            });

            //查询用户详情
            for (Video video : videos) {
                queryUserInfo(video);
            }

            RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
            detailMap.clear();

            for (Video v : videos) {
                detailMap.put(String.valueOf(v.getId()), v);
            }

            logger.info("详情缓存重建完成，共{}条记录", videos.size());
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
        if (existingIds == null || existingIds.isEmpty() || neededCount <= 0) {
            return Collections.emptyList();
        }
        List<Long> idList = existingIds.stream().map(Long::parseLong).toList();
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.listVideosNotIn(idList, sort, neededCount);
        });
    }

    /**
     * 直接从详情 Hash 中移除指定视频条目。
     */
    public void removeFromDetailHash(Long videoId) {
        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        detailMap.remove(String.valueOf(videoId));
    }

    /**
     * 直接更新详情 Hash 中的视频条目。
     */
    public void updateDetailHashEntry(Video video) {
        RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
        detailMap.fastPut(String.valueOf(video.getId()), video);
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

    /**
     * 查询视频表中的user信息
     * @param video
     */
    public void queryUserInfo(Video video){
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            User user = userMapper.getById(video.getUserId());
            video.setUsername(user.getUsername());
            video.setUserImage(user.getImage());
        });
    }

    /**
     * 增量更新视频在排序 ZSet 中的分数（like 和 hot）。
     */
    public void updateVideoSortScore(Long videoId, Video video) {
        String likeKey = RedisKeyUtil.videoListKey(RedisConstant.DEFAULT_GROUP_ID, "like");
        RScoredSortedSet<String> likeZSet = redissonClient.getScoredSortedSet(likeKey);
        if (likeZSet.isExists()) {
            likeZSet.addScore(String.valueOf(videoId), video.getLikedCount() != null ? video.getLikedCount().doubleValue() : 0);
        }

        String hotKey = RedisKeyUtil.videoListKey(RedisConstant.DEFAULT_GROUP_ID, "hot");
        RScoredSortedSet<String> hotZSet = redissonClient.getScoredSortedSet(hotKey);
        if (hotZSet.isExists()) {
            hotZSet.addScore(String.valueOf(videoId), video.getPlayCount() != null ? video.getPlayCount().doubleValue() : 0);
        }
    }

    /**
     * 从数据库查询最新视频状态。
     */
    public Video getVideoFromDB(Long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.getById(videoId);
        });
    }

    /**
     * 增量更新详情 Hash 中某条视频的用户信息（username、userImage）。
     */
    public void updateUserVideoCache(Long userId, String username, String userImage) {
        DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            List<Video> videos = mapper.listByUserId(userId, 0, Integer.MAX_VALUE);
            if (videos == null || videos.isEmpty()) {
                return;
            }

            RMap<String, Video> detailMap = redissonClient.getMap(RedisConstant.VIDEO_DETAIL_HASH);
            for (Video v : videos) {
                Video cached = detailMap.get(String.valueOf(v.getId()));
                if (cached != null) {
                    cached.setUsername(username);
                    cached.setUserImage(userImage);
                    detailMap.put(String.valueOf(v.getId()), cached);
                }
            }
            logger.info("用户 {} 的视频缓存用户信息已更新，共 {} 条视频", userId, videos.size());
        });
    }

}
