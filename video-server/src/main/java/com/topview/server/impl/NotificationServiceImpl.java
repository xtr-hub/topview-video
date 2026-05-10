package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Notification;
import com.topview.mapper.NotificationMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.NotificationService;
import com.topview.util.JsonUtil;
import com.topview.utils.RedisKeyUtil;
import com.topview.vo.NotificationVO;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private RedissonClient redissonClient;

    @Override
    public Result<PageResult<NotificationVO>> listNotifications(int page, int size, String type) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        String notifyKey = RedisKeyUtil.notifyKey(userId);
        RScoredSortedSet<String> sortedSet = redissonClient.getScoredSortedSet(notifyKey);
        long total = sortedSet.size();
        if (total == 0) {
            return Result.success(new PageResult<>(0, new ArrayList<>()));
        }

        int fromIndex = (page - 1) * size;
        if (fromIndex >= total) {
            return Result.success(new PageResult<>(total, new ArrayList<>()));
        }

        Collection<String> idStrs = sortedSet.valueRangeReversed(fromIndex, fromIndex + size - 1);

        if (idStrs == null || idStrs.isEmpty()) {
            return Result.success(new PageResult<>(total, new ArrayList<>()));
        }

        List<Long> ids = new ArrayList<>();
        for (String s : idStrs) {
            try {
                ids.add(Long.parseLong(s));
            } catch (NumberFormatException e) {
                // ignore invalid
            }
        }

        List<Notification> notifications = notificationMapper.listByIds(ids);
        List<NotificationVO> voList = new ArrayList<>();
        if (notifications != null) {
            for (Notification n : notifications) {
                NotificationVO vo = new NotificationVO();
                JsonUtil.copyToTargetObject(n, vo);
                voList.add(vo);
            }
        }

        return Result.success(new PageResult<>(total, voList));
    }

    @Override
    public Result markRead(Long notificationId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        notificationMapper.markRead(notificationId, userId);
        return Result.success();
    }

    @Override
    public Result markAllRead() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        notificationMapper.markAllRead(userId);
        return Result.success();
    }

    @Override
    public Result<Long> getUnreadCount() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        Long count = notificationMapper.countUnreadByUserId(userId);
        return Result.success(count != null ? count : 0L);
    }
}
