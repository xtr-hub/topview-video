package com.topview.config;

import com.topview.annotation.Bean;
import com.topview.annotation.Configuration;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

@Configuration
public class RedissonConfig {

    /**
     * 获取 RedissonClient
     */
    @Bean
    public RedissonClient getClient() {

        // 支持环境变量配置 Redis
        String redisHost = System.getenv("REDIS_HOST");
        String redisPort = System.getenv("REDIS_PORT");
        String redisPassword = System.getenv("REDIS_PASSWORD");
        
        String host = redisHost != null ? redisHost : "192.168.100.128";
        String port = redisPort != null ? redisPort : "6379";
        String password = redisPassword != null ? redisPassword : "123321";

        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://" + host + ":" + port)
                .setPassword(password)
                .setDatabase(0)
                .setConnectionMinimumIdleSize(10)   // 最小连接数
                .setConnectionPoolSize(64)          // 连接池大小
                .setIdleConnectionTimeout(10000)    // 空闲连接超时
                .setConnectTimeout(10000)           // 连接超时
                .setDatabase(1)                     // 数据库
                .setRetryAttempts(3)                // 重试次数
                .setRetryInterval(1500);            // 重试间隔

        return Redisson.create(config);
    }

    /**
     * 关闭连接
     */
    public static void shutdown(RedissonClient redissonClient) {
        if (redissonClient != null && !redissonClient.isShutdown()) {
            redissonClient.shutdown();
        }
    }
}
