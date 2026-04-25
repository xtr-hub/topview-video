package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.dto.UserDTO;
import com.topview.entity.User;
import com.topview.mapper.UserMapper;
import com.topview.result.Result;
import com.topview.server.UserServer;
import com.topview.util.JsonUtil;
import com.topview.utils.CodeUtil;
import com.topview.utils.JwtUtil;
import com.topview.utils.RegexUtils;
import com.topview.vo.UserVO;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserServerImpl implements UserServer {
    
    private static final Logger logger = LoggerFactory.getLogger(UserServerImpl.class);

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<String> login(UserDTO userDTO) {
        logger.info("开始处理登录请求");
        if (userDTO.getPhone() != null) {
            logger.debug("使用手机号登录");
            return loginByPhone(userDTO);
        } else if (userDTO.getUsername() != null) {
            logger.debug("使用用户名登录");
            return loginByUsername(userDTO);
        }
        logger.warn("登录信息不完善");
        return Result.error("信息不完善");
    }

    private Result<String> loginByPhone(UserDTO userDTO) {
        String phone = userDTO.getPhone();
        String code = userDTO.getCode();
        String password = userDTO.getPassword();

        if (phone == null || phone.isEmpty()) {
            logger.warn("手机号为空");
            return Result.error("手机号不能为空");
        }

        if (code == null || code.isEmpty()) {
            logger.warn("验证码为空");
            return Result.error("验证码不能为空");
        }

        if (RegexUtils.isPhoneInvalid(phone)) {
            logger.warn("手机号格式错误: {}", phone);
            return Result.error("手机号格式错误");
        }

        String key = RedisConstant.LOGIN_CODE + phone;
        RBucket<String> bucket = redissonClient.getBucket(key);
        String storedCode = bucket.get();

        if (storedCode == null) {
            logger.warn("验证码已过期，手机号: {}", phone);
            return Result.error("验证码已过期，请重新获取");
        }

        if (!storedCode.equals(code)) {
            logger.warn("验证码错误，手机号: {}", phone);
            return Result.error("验证码错误");
        }

        logger.debug("验证码校验通过，查询用户");
        User user = userMapper.getByPhone(phone);

        if (user == null) {
            logger.info("用户不存在，自动注册，手机号: {}", phone);
            user = new User();
            user.setPhone(phone);
            if (password != null && !password.isEmpty()) {
                user.setPassword(JwtUtil.hashPassword(password));
            }
            user.setRole((byte) 0);
            user.setCreateTime(LocalDateTime.now());
            user.setCreateTime(LocalDateTime.now());
            try {
                userMapper.insert(user);
                user = userMapper.getByPhone(phone);
                logger.info("用户自动注册成功，ID: {}", user.getId());
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                    logger.debug("检测到并发注册，重新查询用户");
                    user = userMapper.getByPhone(phone);
                    if (user == null) {
                        logger.error("用户创建失败", e);
                        throw new RuntimeException("用户创建失败", e);
                    }
                } else {
                    logger.error("用户注册失败", e);
                    throw e;
                }
            }
        }

        bucket.delete();
        logger.debug("删除Redis中的验证码");

        String token = generateToken(user.getId());
        logger.info("登录成功，用户ID: {}", user.getId());
        return Result.success(token);
    }

    private Result<String> loginByUsername(UserDTO userDTO) {
        String username = userDTO.getUsername();
        String password = userDTO.getPassword();

        if (username == null || username.isEmpty()) {
            logger.warn("用户名为空");
            return Result.error("用户名不能为空");
        }

        if (password == null || password.isEmpty()) {
            logger.warn("密码为空");
            return Result.error("密码不能为空");
        }

        logger.debug("查询用户: {}", username);
        User user = userMapper.getByUsername(username);

        if (user == null) {
            logger.warn("用户不存在: {}", username);
            return Result.error("用户不存在");
        }

        if (!JwtUtil.verifyPassword(password, user.getPassword())) {
            logger.warn("密码错误，用户名: {}", username);
            return Result.error("密码错误");
        }

        String token = generateToken(user.getId());
        logger.info("用户名登录成功，用户ID: {}", user.getId());
        return Result.success(token);
    }

    private String generateToken(Long userId) {
        String token = UUID.randomUUID().toString();
        String tokenKey = RedisConstant.USER_TOKEN + token;
        RBucket<Long> userTokenBucket = redissonClient.getBucket(tokenKey);
        userTokenBucket.set(userId, Duration.of(RedisConstant.USER_TOKEN_TTL, ChronoUnit.MINUTES));
        logger.debug("生成Token，用户ID: {}", userId);
        return token;
    }

    @Override
    public Result sendCode(String phone) {
        logger.debug("开始发送验证码，手机号: {}", phone);
        if (RegexUtils.isPhoneInvalid(phone)) {
            logger.warn("手机号格式错误: {}", phone);
            return Result.error("手机号格式错误");
        }

        String key = RedisConstant.LOGIN_CODE + phone;
        RBucket<String> bucket = redissonClient.getBucket(key);

        if (bucket.get() != null) {
            logger.warn("请求过于频繁，手机号: {}", phone);
            return Result.error("请求过于频繁，请稍后再试");
        }

        String code = CodeUtil.getCode();
        bucket.set(code, Duration.of(RedisConstant.LOGIN_CODE_TTL, ChronoUnit.MINUTES));
        logger.info("验证码已生成并缓存: {}", code);
        System.out.println("发送验证码：" + code);
        return Result.success();
    }

    @Override
    public Result<UserVO> getUserInfo() {
        Long userId = BaseContext.getCurrentId();
        if(userId == null) {
            logger.warn("未获取到当前用户ID");
            return Result.error("请先登录");
        }
        logger.debug("查询用户信息，用户ID: {}", userId);
        User user = userMapper.getById(userId);
        if(user == null) {
            logger.warn("用户不存在，ID: {}", userId);
            return Result.error("用户不存在");
        }
        UserVO userVO = new UserVO();
        JsonUtil.copyToTargetObject(user, userVO);
        logger.info("获取用户信息成功，用户ID: " + userId);
        return Result.success(userVO);
    }

    @Override
    public Result updateUserInfo(UserDTO userDTO) {
        User user = new User();
        JsonUtil.copyToTargetObject(userDTO, user);
        Long userId = BaseContext.getCurrentId();
        user.setId(userId);
        logger.info("更新用户信息：{}", user);
        userMapper.update(user);
        return Result.success();
    }

}
