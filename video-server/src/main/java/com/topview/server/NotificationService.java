package com.topview.server;

import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.vo.NotificationVO;

public interface NotificationService {
    Result<PageResult<NotificationVO>> listNotifications(int page, int size, String type);

    Result markRead(Long notificationId);

    Result markAllRead();

    Result<Long> getUnreadCount();
}
