package com.topview.config;

import com.topview.annotation.Bean;
import com.topview.annotation.Configuration;
import com.topview.constant.RedisConstant;
import com.topview.listener.CacheRebuildListener;
import com.topview.mapper.VideoMapper;
import com.topview.service.CacheRebuildService;
import com.topview.session.SqlSessionFactory;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 异步缓存重建配置。
 * 依赖通过 @Bean 方法参数注入，容器自动解析。
 */
@Configuration
public class AsyncConfig {

    private static final Logger logger = LoggerFactory.getLogger(AsyncConfig.class);

    @Bean
    public ThreadPoolExecutor cacheRebuildExecutor() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2, 4, 60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                newThreadFactory(),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        logger.info("缓存重建线程池已创建: core=2, max=4, queue=100");
        return executor;
    }

    @Bean
    public CacheRebuildService cacheRebuildService(
            RedissonClient redissonClient,
            SqlSessionFactory sqlSessionFactory) {
        CacheRebuildService service = new CacheRebuildService();
        service.setRedissonClient(redissonClient);
        service.setVideoMapper(getVideoMapper(sqlSessionFactory));
        service.setExecutor(cacheRebuildExecutor());
        logger.info("CacheRebuildService 已创建");
        return service;
    }

    @Bean
    public CacheRebuildListener cacheRebuildListener(
            RedissonClient redissonClient,
            SqlSessionFactory sqlSessionFactory) {
        CacheRebuildListener listener = new CacheRebuildListener();
        listener.setRedissonClient(redissonClient);
        listener.setVideoMapper(getVideoMapper(sqlSessionFactory));
        listener.setExecutor(cacheRebuildExecutor());
        listener.setCacheRebuildService(cacheRebuildService(redissonClient, sqlSessionFactory));
        listener.register();
        return listener;
    }

    @Bean
    public RTopic cacheRebuildTopic(
            RedissonClient redissonClient,
            SqlSessionFactory sqlSessionFactory) {
        RTopic topic = cacheRebuildListener(redissonClient, sqlSessionFactory).getTopic();
        logger.info("cacheRebuildTopic Bean 已创建");
        return topic;
    }

    private VideoMapper getVideoMapper(SqlSessionFactory factory) {
        return factory.getSqlSession().getMapper(VideoMapper.class);
    }

    private static ThreadFactory newThreadFactory() {
        return new ThreadFactory() {
            private final AtomicInteger counter = new AtomicInteger(0);
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "cache-rebuild-" + counter.incrementAndGet());
                t.setDaemon(true);
                return t;
            }
        };
    }
}
