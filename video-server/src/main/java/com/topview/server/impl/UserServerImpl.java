package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.dto.UserDTO;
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
import java.util.UUID;

@Service
public class UserServerImpl implements UserServer {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private UserMapper userMapper;

    @Override
public Result<String> login(UserDTO userDTO) {
    if (userDTO.getPhone() == null && userDTO.getUsername() == null)
        return Result.error("信息不完善");

    if (userDTO.getPassword() == null || userDTO.getPassword().isEmpty())
        return Result.error("密码不能为空");

    String phone = userDTO.getPhone();
    String username = userDTO.getUsername();

    // 手机号登录需要验证码
    if (phone != null) {
        String key = RedisConstant.LOGIN_CODE + phone;
        RBucket<String> bucket = redissonClient.getBucket(key);
        String storedCode = bucket.get();

        if (storedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }

        if (!storedCode.equals(userDTO.getCode())) {
            return Result.error("验证码错误");
        }

        // 验证成功后删除验证码
        bucket.delete();
    }

    // 查询用户
    User queryUser;
    if (username != null) {
        queryUser = userMapper.getByUsername(username);
    } else if (phone != null) {
        queryUser = userMapper.getByPhone(phone);
    } else {
        return Result.error("信息不完善");
    }
    
    // 用户不存在则注册
    if (queryUser == null) {
        if (phone == null) {
            return Result.error("新用户注册必须提供手机号");
        }

        queryUser = new User();
        JsonUtil.copyToTargetObject(userDTO, queryUser);
        queryUser.setPassword(JwtUtil.hashPassword(userDTO.getPassword()));
        queryUser.setRole((byte) 0);
        userMapper.insert(queryUser);
    } else {
        // 老用户验证密码
        if (!JwtUtil.verifyPassword(userDTO.getPassword(), queryUser.getPassword())) {
            return Result.error("密码错误");
        }
    }

    // 生成令牌
    String token = UUID.randomUUID().toString();
    String tokenKey = RedisConstant.USER_TOKEN + token;
    RBucket<Long> userTokenBucket = redissonClient.getBucket(tokenKey);
    userTokenBucket.set(queryUser.getId(), Duration.of(RedisConstant.USER_TOKEN_TTL, ChronoUnit.MINUTES));

    return Result.success(token);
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
