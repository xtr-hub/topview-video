package com.topview.server.impl;

import com.topview.dto.UserDTO;
import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.entity.User;
import com.topview.mapper.UserMapper;
import com.topview.result.Result;
import com.topview.server.UserServer;
import com.topview.util.JsonUtil;
import com.topview.utils.CodeUtil;
import com.topview.utils.JwtUtil;
import com.topview.utils.RegexUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Service
public class UserServerImpl implements UserServer {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<String> login(UserDTO userDTO) {
        //校验信息合法性
        String phone = userDTO.getPhone();
        String code = userDTO.getCode();
        if(RegexUtils.isPhoneInvalid(phone)) return Result.error("手机号格式不正确");
        if(RegexUtils.isCodeInvalid(code)) return Result.error("验证码错误");
        String key = RedisConstant.LOGIN_CODE + phone;
        RBucket<String> bucket = redissonClient.getBucket(key);
        if(!bucket.get().equals(code)) return Result.error("验证码错误");
        //插入数据库
        User user = new User();
        JsonUtil.copyToTargetObject(userDTO, user);
        user.setRole((byte) 0);
        userMapper.insert(user);
        //生成令牌
        //JwtUtil.generateToken();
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
        if (bucket.get() != null) {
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
