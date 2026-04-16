package com.topview.server.impl;

import com.topview.DTO.UserDTO;
import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.result.Result;
import com.topview.server.UserServer;
import com.topview.utils.CodeUtil;
import com.topview.utils.RegexUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.concurrent.TimeUnit;

@Service
public class UserServerImpl implements UserServer {

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public Result<String> login(UserDTO userDTO) {
        return null;
    }

    @Override
    public Result sendCode(String phone) {
        //校验手机号
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.error("手机号格式错误");
        }
        String key = RedisConstant.LOGIN_CODE + phone;
        RBucket<String> bucket = redissonClient.getBucket(key);
        if(bucket.get() != null) {
            return Result.error("请求过于频繁，请稍后再试");
        }
        String code = CodeUtil.getCode();
        //存入Redis
        bucket.set(code, Duration.of(RedisConstant.LOGIN_CODE_TTL, ChronoUnit.MINUTES));
        //发送验证码
        System.out.println("发送验证码：" + code);
        return Result.success();
    }

}
