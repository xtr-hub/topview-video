package com.topview.fliter;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import com.topview.annotation.Autowired;
import com.topview.annotation.Filters;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.result.Result;
import com.topview.util.JsonUtil;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Filters
public class TokenFilter extends Filter {

    private static final Logger logger = LoggerFactory.getLogger(TokenFilter.class);

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (path.equals("/user/login") || path.equals("/user/code") || path.equals("/api/video/list")
                || (path.matches("/api/video/\\d+") && method.equals("GET"))) {
            logger.debug("白名单路径，跳过Token校验: {}", path);
            chain.doFilter(exchange);
            return;
        }

        logger.debug("开始Token校验，路径: {}", path);
        List<String> authorization = exchange.getRequestHeaders().get("authorization");
        if (authorization == null || authorization.isEmpty()) {
            logger.warn("令牌校验失败，未提供authorization头");
            sendMessage(exchange, "令牌校验失败");
            return;
        }
        String key = RedisConstant.USER_TOKEN + authorization.get(0).substring(7);//坑！authorization标准格式前面会加上"Bearer "前缀
        RBucket<Long> bucket = redissonClient.getBucket(key);
        Long userId = bucket.get();
        if (userId == null) {
            logger.warn("令牌不存在或已过期");
            sendMessage(exchange, "令牌不存在");
            return;
        }
        bucket.expire(Duration.of(RedisConstant.USER_TOKEN_TTL, ChronoUnit.MINUTES));
        BaseContext.setCurrentId(userId);
        logger.debug("令牌校验成功，用户ID: {}", userId);
        System.out.println("令牌校验成功");
        chain.doFilter(exchange);
    }

    @Override
    public String description() {
        return "";
    }

    private void sendMessage(HttpExchange exchange, String message) throws IOException {
        Result<?> result = Result.error(message);
        String json = JsonUtil.toJson(result);//转为json

        exchange.getResponseHeaders().set("Content-Type", "application/json;charset=utf-8");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(401, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            //写入ResponseBody
            os.write(bytes);
        }
    }

}
