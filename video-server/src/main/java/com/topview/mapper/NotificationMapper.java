package com.topview.mapper;

import com.topview.annotation.InsertProvider;
import com.topview.annotation.Mapper;
import com.topview.annotation.SelectProvider;
import com.topview.annotation.UpdateProvider;
import com.topview.entity.Notification;
import com.topview.provider.NotificationProvider;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @InsertProvider(type = NotificationProvider.class, method = "insert")
    int insert(Notification notification);

    @SelectProvider(type = NotificationProvider.class, method = "listByIds")
    List<Notification> listByIds(List<Long> ids);

    @SelectProvider(type = NotificationProvider.class, method = "countByUserId")
    Long countByUserId(Long userId, String type);

    @SelectProvider(type = NotificationProvider.class, method = "countUnreadByUserId")
    Long countUnreadByUserId(Long userId);

    @UpdateProvider(type = NotificationProvider.class, method = "markRead")
    int markRead(Long notificationId, Long userId);

    @UpdateProvider(type = NotificationProvider.class, method = "markAllRead")
    int markAllRead(Long userId);

    @SelectProvider(type = NotificationProvider.class, method = "getLatestIdByUserId")
    Long getLatestIdByUserId(Long userId);
}
