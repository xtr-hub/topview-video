package com.topview.config;

import com.topview.annotation.Autowired;
import com.topview.annotation.Bean;
import com.topview.annotation.Configuration;
import com.topview.constant.RedisConstant;
import com.topview.listener.CacheRebuildListener;
import com.topview.mapper.VideoMapper;
import com.topview.service.CacheRebuildService;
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
 * 注意：DI 框架的 @Bean 方法不支持参数，所以所有依赖通过 @Autowired 字段注入。
 */
@Configuration
public class AsyncConfig {

    private static final Logger logger = LoggerFactory.getLogger(AsyncConfig.class);

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private VideoMapper videoMapper;

    @Bean
    public ThreadPoolExecutor cacheRebuildExecutor() {
        return new ThreadPoolExecutor(
                2, 4, 60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                newThreadFactory(),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
    }

    @Bean
    public CacheRebuildService cacheRebuildService() {
        CacheRebuildService service = new CacheRebuildService();
        service.setRedissonClient(redissonClient);
        service.setVideoMapper(videoMapper);
        service.setExecutor(cacheRebuildExecutor());
        return service;
    }

    @Bean
    public CacheRebuildListener cacheRebuildListener() {
        CacheRebuildListener listener = new CacheRebuildListener();
        listener.setRedissonClient(redissonClient);
        listener.setVideoMapper(videoMapper);
        listener.setExecutor(cacheRebuildExecutor());
        listener.setCacheRebuildService(cacheRebuildService());
        listener.register();
        logger.info("已订阅缓存重建 Topic: {}", RedisConstant.CACHE_REBUILD_TOPIC);
        return listener;
    }

    //无参@Bean，仅暴露 RTopic 供 DI 注入。确保 cacheRebuildListener() 已执行。
    @Bean
    public RTopic cacheRebuildTopic() {
        //cacheRebuildListener()已被createBean()调用过或即将被调用，
        //通过方法调用确保执行顺序（DI 框架的createBean会缓存@Bean结果，不会重复执行）
        return cacheRebuildListener().getTopic();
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
