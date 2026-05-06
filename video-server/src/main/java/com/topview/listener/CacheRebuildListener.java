package com.topview.listener;

import com.topview.constant.RedisConstant;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.message.CacheRebuildMessage;
import com.topview.service.CacheRebuildService;
import org.redisson.api.RLock;
import org.redisson.api.RMap;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 缓存重建消息监听器。
 * 不由 @Service 扫描，由 AsyncConfig 的 @Bean 方法手动创建并注入依赖。
 */
public class CacheRebuildListener {

    private static final Logger logger = LoggerFactory.getLogger(CacheRebuildListener.class);
    private static volatile RTopic sharedTopic;

    private RedissonClient redissonClient;
    private VideoMapper videoMapper;
    private CacheRebuildService cacheRebuildService;
    private ThreadPoolExecutor executor;

    public void setRedissonClient(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    public void setVideoMapper(VideoMapper videoMapper) {
        this.videoMapper = videoMapper;
    }

    public void setCacheRebuildService(CacheRebuildService cacheRebuildService) {
        this.cacheRebuildService = cacheRebuildService;
    }

    public void setExecutor(ThreadPoolExecutor executor) {
        this.executor = executor;
    }

    public RTopic getTopic() {
        return sharedTopic;
    }

    public static RTopic getSharedTopic() {
        return sharedTopic;
    }

    /**
     * 注册到 Redis Topic，开始监听缓存重建消息。
     */
    public void register() {
        if (sharedTopic != null) {
            logger.debug("缓存重建 Topic 已订阅，跳过");
            return;
        }
        logger.info("开始注册缓存重建 Topic");
        sharedTopic = redissonClient.getTopic(RedisConstant.CACHE_REBUILD_TOPIC);
        logger.info("已订阅缓存重建 Topic: {}", RedisConstant.CACHE_REBUILD_TOPIC);
        sharedTopic.addListener(CacheRebuildMessage.class, (CharSequence channel, CacheRebuildMessage msg) -> {
            logger.info("收到缓存重建消息: {}", msg);
            executor.submit(() -> {
                try {
                    switch (msg.getType()) {
                        case SORT_CACHE -> {
                            logger.info("触发重建排序缓存: groupId={}, sort={}", msg.getGroupId(), msg.getSort());
                            cacheRebuildService.rebuildSortCache(msg.getGroupId(), msg.getSort());
                        }
                        case DETAIL_HASH -> {
                            logger.info("触发重建详情缓存");
                            cacheRebuildService.rebuildDetailHashCache();
                        }
                        case GROUP_COMPUTE -> logger.info("收到分组计算消息，暂未实现: userId={}", msg.getGroupId());
                    }
                } catch (Exception e) {
                    logger.error("处理缓存重建消息失败", e);
                }
            });
        });
    }
}
