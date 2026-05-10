package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.Notification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationProvider {

    public ProviderSQL insert(Notification notification) {
        String sql = "insert into notification (user_id, type, title, content, video_id, is_read, create_time) values (?, ?, ?, ?, ?, ?, ?)";
        return new ProviderSQL(sql, new Object[]{
            notification.getUserId(), notification.getType(), notification.getTitle(),
            notification.getContent(), notification.getVideoId(), notification.getIsRead(),
            LocalDateTime.now()
        });
    }

    public ProviderSQL listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ProviderSQL("SELECT * FROM notification WHERE 1=0", new Object[0]);
        }
        StringBuilder sql = new StringBuilder("SELECT id, user_id, type, title, content, video_id, is_read, create_time FROM notification WHERE id IN (");
        for (int i = 0; i < ids.size(); i++) {
            sql.append(i == 0 ? "?" : ", ?");
        }
        sql.append(")");
        return new ProviderSQL(sql.toString(), ids.toArray());
    }

    public ProviderSQL countByUserId(Long userId, String type) {
        if (type != null && !type.isEmpty()) {
            String sql = "select count(*) from notification where user_id = ? and type = ?";
            return new ProviderSQL(sql, new Object[]{userId, type});
        }
        String sql = "select count(*) from notification where user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId});
    }

    public ProviderSQL countUnreadByUserId(Long userId) {
        String sql = "select count(*) from notification where user_id = ? and is_read = 0";
        return new ProviderSQL(sql, new Object[]{userId});
    }

    public ProviderSQL markRead(Long notificationId, Long userId) {
        String sql = "update notification set is_read = 1 where id = ? and user_id = ?";
        return new ProviderSQL(sql, new Object[]{notificationId, userId});
    }

    public ProviderSQL markAllRead(Long userId) {
        String sql = "update notification set is_read = 1 where user_id = ? and is_read = 0";
        return new ProviderSQL(sql, new Object[]{userId});
    }

    public ProviderSQL getLatestIdByUserId(Long userId) {
        String sql = "select id from notification where user_id = ? order by id desc limit 1";
        return new ProviderSQL(sql, new Object[]{userId});
    }
}
