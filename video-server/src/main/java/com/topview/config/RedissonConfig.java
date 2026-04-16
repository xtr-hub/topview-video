package com.topview.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

public class RedissonConfig {

    private static RedissonClient redisson;

    /**
     * 初始化 Redisson（单例）
     */
    public static RedissonClient init() {
        if (redisson != null) {
            return redisson;
        }

        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://localhost:6379")
                .setPassword("123321")      // 没有密码可去掉
                .setDatabase(0)
                .setConnectionMinimumIdleSize(10)   // 最小连接数
                .setConnectionPoolSize(64)          // 连接池大小
                .setIdleConnectionTimeout(10000)    // 空闲连接超时
                .setConnectTimeout(10000)           // 连接超时
                .setRetryAttempts(3)                // 重试次数
                .setRetryInterval(1500);            // 重试间隔

        redisson = Redisson.create(config);
        return redisson;
    }

    /**
     * 获取 RedissonClient
     */
    public static RedissonClient getClient() {
        if (redisson == null) {
            return init();
        }
        return redisson;
    }

    /**
     * 关闭连接
     */
    public static void shutdown() {
        if (redisson != null && !redisson.isShutdown()) {
            redisson.shutdown();
        }
    }
}
