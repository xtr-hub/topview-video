package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Follow;
import com.topview.entity.Notification;
import com.topview.entity.User;
import com.topview.mapper.FollowMapper;
import com.topview.mapper.NotificationMapper;
import com.topview.mapper.UserMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.FollowService;
import com.topview.util.JsonUtil;
import com.topview.utils.RedisKeyUtil;
import com.topview.vo.UserVO;
import org.redisson.api.RSet;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class FollowServiceImpl implements FollowService {

    @Autowired
    private FollowMapper followMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public Result follow(Long targetUserId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        if (userId.equals(targetUserId)) {
            return Result.error("不能关注自己");
        }

        Long exists = followMapper.existsByUserIdAndTargetUserId(userId, targetUserId);
        if (exists != null && exists > 0) {
            return Result.error("已关注该用户");
        }

        Follow follow = new Follow();
        follow.setUserId(userId);
        follow.setTargetUserId(targetUserId);
        followMapper.insert(follow);

        RSet<String> followingSet = redissonClient.getSet(RedisKeyUtil.followingKey(userId));
        followingSet.add(String.valueOf(targetUserId));

        // 向被关注用户发送通知
        User follower = userMapper.getById(userId);
        String followerName = follower != null && follower.getUsername() != null ? follower.getUsername() : "用户";
        Notification notification = new Notification();
        notification.setUserId(targetUserId);
        notification.setType("follow");
        notification.setTitle("新关注");
        notification.setContent(followerName + " 关注了你");
        notification.setIsRead((byte) 0);
        notificationMapper.insert(notification);
        Long notificationId = notificationMapper.getLatestIdByUserId(targetUserId);
        if (notificationId != null) {
            RScoredSortedSet<String> notifySet = redissonClient.getScoredSortedSet(RedisKeyUtil.notifyKey(targetUserId));
            notifySet.add(System.currentTimeMillis(), String.valueOf(notificationId));
        }

        return Result.success();
    }

    @Override
    public Result unfollow(Long targetUserId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        followMapper.deleteByUserIdAndTargetUserId(userId, targetUserId);

        RSet<String> followingSet = redissonClient.getSet(RedisKeyUtil.followingKey(userId));
        followingSet.remove(String.valueOf(targetUserId));

        return Result.success();
    }

    @Override
    public Result<PageResult<UserVO>> listFollowing(int page, int size) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Long total = followMapper.countFollowing(userId);
        if (total == null) total = 0L;

        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult<>(0, new ArrayList<>()));
        }

        List<User> users = followMapper.listFollowing(userId, fromIndex, size);
        List<UserVO> voList = new ArrayList<>();
        if (users != null) {
            for (User u : users) {
                UserVO vo = new UserVO();
                JsonUtil.copyToTargetObject(u, vo);
                voList.add(vo);
            }
        }

        return Result.success(new PageResult<>(total, voList));
    }

    @Override
    public Result<PageResult<UserVO>> listFollowers(int page, int size) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Long total = followMapper.countFollowers(userId);
        if (total == null) total = 0L;

        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult<>(0, new ArrayList<>()));
        }

        List<User> users = followMapper.listFollowers(userId, fromIndex, size);
        List<UserVO> voList = new ArrayList<>();
        if (users != null) {
            for (User u : users) {
                UserVO vo = new UserVO();
                JsonUtil.copyToTargetObject(u, vo);
                voList.add(vo);
            }
        }

        return Result.success(new PageResult<>(total, voList));
    }

    @Override
    public Result<Boolean> getFollowStatus(Long targetUserId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.success(false);
        }

        RSet<String> followingSet = redissonClient.getSet(RedisKeyUtil.followingKey(userId));
        if (followingSet.contains(String.valueOf(targetUserId))) {
            return Result.success(true);
        }

        Long exists = followMapper.existsByUserIdAndTargetUserId(userId, targetUserId);
        return Result.success(exists != null && exists > 0);
    }
}
