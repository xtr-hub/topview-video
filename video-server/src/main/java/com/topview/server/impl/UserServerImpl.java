package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.dto.UserDTO;
import com.topview.entity.User;
import com.topview.mapper.UserMapper;
import com.topview.model.FilePart;
import com.topview.model.ParseResult;
import com.topview.result.Result;
import com.topview.server.UserServer;
import com.topview.server.impl.VideoServerImpl;
import com.topview.util.JsonUtil;
import com.topview.utils.FileUtil;
import com.topview.utils.RedisKeyUtil;
import com.topview.utils.CodeUtil;
import com.topview.utils.JwtUtil;
import com.topview.utils.RegexUtils;
import com.topview.vo.UserVO;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.io.IOException;
import java.util.UUID;

@Service
public class UserServerImpl implements UserServer {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheRebuildService cacheRebuildService;

    @Override
    public Result<String> login(UserDTO userDTO) {
        if (userDTO.getPhone() != null) {
            return loginByPhone(userDTO);
        } else if (userDTO.getUsername() != null) {
            return loginByUsername(userDTO);
        }
        return Result.error("信息不完善");
    }

    private Result<String> loginByPhone(UserDTO userDTO) {
        String phone = userDTO.getPhone();
        String code = userDTO.getCode();
        String password = userDTO.getPassword();

        if (phone == null || phone.isEmpty()) {
            return Result.error("手机号不能为空");
        }

        if (code == null || code.isEmpty()) {
            return Result.error("验证码不能为空");
        }

        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.error("手机号格式错误");
        }

        String key = RedisKeyUtil.loginCodeKey(phone);
        RBucket<String> bucket = redissonClient.getBucket(key);
        String storedCode = bucket.get();

        if (storedCode == null) {
            return Result.error("验证码已过期，请重新获取");
        }

        if (!storedCode.equals(code)) {
            return Result.error("验证码错误");
        }

        User user = userMapper.getByPhone(phone);

        if (user == null) {
            user = new User();
            user.setPhone(phone);
            if (password != null && !password.isEmpty()) {
                user.setPassword(JwtUtil.hashPassword(password));
            }
            user.setRole((byte) 0);
            user.setUsername(userDTO.getUsername());
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            try {
                userMapper.insert(user);
                user = userMapper.getByPhone(phone);
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                    user = userMapper.getByPhone(phone);
                    if (user == null) {
                        throw new RuntimeException("用户创建失败", e);
                    }
                } else {
                    throw e;
                }
            }
        }

        bucket.delete();

        String token = generateToken(user.getId());
        return Result.success(token);
    }

    private Result<String> loginByUsername(UserDTO userDTO) {
        String username = userDTO.getUsername();
        String password = userDTO.getPassword();

        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }

        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }

        User user = userMapper.getByUsername(username);

        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!JwtUtil.verifyPassword(password, user.getPassword())) {
            return Result.error("密码错误");
        }

        String token = generateToken(user.getId());
        return Result.success(token);
    }

    private String generateToken(Long userId) {
        String token = UUID.randomUUID().toString();
        String tokenKey = RedisKeyUtil.userTokenKey(token);
        RBucket<Long> userTokenBucket = redissonClient.getBucket(tokenKey);
        userTokenBucket.set(userId, Duration.of(RedisConstant.USER_TOKEN_TTL, ChronoUnit.MINUTES));
        return token;
    }

    @Override
    public Result sendCode(String phone) {
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.error("手机号格式错误");
        }

        String key = RedisKeyUtil.loginCodeKey(phone);
        RBucket<String> bucket = redissonClient.getBucket(key);

        if (bucket.get() != null) {
            return Result.error("请求过于频繁，请稍后再试");
        }

        String code = CodeUtil.getCode();
        bucket.set(code, Duration.of(RedisConstant.LOGIN_CODE_TTL, ChronoUnit.MINUTES));
        System.out.println("发送验证码：" + code);
        return Result.success();
    }

    @Override
    public Result<UserVO> getUserInfo() {
        Long userId = BaseContext.getCurrentId();
        if(userId == null) {
            return Result.error("请先登录");
        }
        User user = userMapper.getById(userId);
        if(user == null) {
            return Result.error("用户不存在");
        }
        UserVO userVO = new UserVO();
        JsonUtil.copyToTargetObject(user, userVO);
        return Result.success(userVO);
    }

    @Override
    public Result updateUserInfo(UserDTO userDTO) {
        User user = new User();
        JsonUtil.copyToTargetObject(userDTO, user);
        Long userId = BaseContext.getCurrentId();
        user.setId(userId);
        userMapper.update(user);

        // 如果更新了用户名或头像，同步更新该用户所有视频的缓存
        if (userDTO.getUsername() != null || userDTO.getImage() != null) {
            User updated = userMapper.getById(userId);
            if (updated != null) {
                cacheRebuildService.updateUserVideoCache(userId, updated.getUsername(), updated.getImage());
            }
        }

        return Result.success();
    }

    @Override
    public Result<String> uploadAvatar(ParseResult parse) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        if (parse == null || parse.getFiles() == null || parse.getFiles().isEmpty()) {
            return Result.error("请选择要上传的头像");
        }

        FilePart file = parse.getFiles().values().iterator().next();
        if (file.getContentType() == null || !file.getContentType().startsWith("image")) {
            return Result.error("请上传图片格式文件");
        }

        byte[] data = file.getData();
        if (data == null || data.length == 0) {
            return Result.error("图片不能为空");
        }

        String ext = ".jpg";
        String filename = file.getFilename();
        if (filename != null && filename.contains(".")) {
            ext = filename.substring(filename.lastIndexOf("."));
        }
        String uuidName = UUID.nameUUIDFromBytes(data) + ext;

        try {
            FileUtil.write(data, VideoServerImpl.IMAGE_PATH, uuidName);
        } catch (IOException e) {
            return Result.error("头像上传失败: " + e.getMessage());
        }

        String avatarUrl = VideoServerImpl.BASE_URL + "/uploads/image/" + uuidName;

        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setImage(avatarUrl);
        userMapper.update(updateUser);

        cacheRebuildService.updateUserVideoCache(userId, null, avatarUrl);

        return Result.success(avatarUrl);
    }

}
