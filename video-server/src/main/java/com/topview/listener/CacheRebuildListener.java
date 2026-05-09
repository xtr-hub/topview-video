package com.topview.listener;

import com.topview.constant.RedisConstant;
import com.topview.session.SqlSessionFactory;
import com.topview.message.CacheRebuildMessage;
import com.topview.server.impl.CacheRebuildService;
import com.topview.util.RedisKeyUtil;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 缓存重建消息监听器。
 * 不由 @Service 扫描，由 AsyncConfig 的 @Bean 方法手动创建并注入依赖。
 */
public class CacheRebuildListener {

    private static final Logger logger = LoggerFactory.getLogger(CacheRebuildListener.class);
    private static volatile RTopic sharedTopic;

    private RedissonClient redissonClient;
    private SqlSessionFactory sqlSessionFactory;
    private CacheRebuildService cacheRebuildService;
    private ThreadPoolExecutor executor;

    public void setRedissonClient(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    public void setSqlSessionFactory(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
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
            return;
        }
        sharedTopic = redissonClient.getTopic(RedisKeyUtil.cacheRebuildTopicKey());
        sharedTopic.addListener(CacheRebuildMessage.class, (CharSequence channel, CacheRebuildMessage msg) -> {
            executor.submit(() -> {
                try {
                    switch (msg.getType()) {
                        case SORT_CACHE ->
                            cacheRebuildService.rebuildSortCache(msg.getGroupId(), msg.getSort());
                        case DETAIL_HASH ->
                            cacheRebuildService.rebuildDetailHashCache();
                    }
                } catch (Exception e) {
                    logger.error("处理缓存重建消息失败", e);
                }
            });
        });
    }
}
