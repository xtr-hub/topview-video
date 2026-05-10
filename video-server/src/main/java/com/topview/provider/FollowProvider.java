package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.Follow;

import java.time.LocalDateTime;

public class FollowProvider {

    public ProviderSQL insert(Follow follow) {
        String sql = "insert into follow (user_id, target_user_id, create_time) values (?, ?, ?)";
        return new ProviderSQL(sql, new Object[]{
            follow.getUserId(), follow.getTargetUserId(), LocalDateTime.now()
        });
    }

    public ProviderSQL deleteByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        String sql = "delete from follow where user_id = ? and target_user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId, targetUserId});
    }

    public ProviderSQL existsByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        String sql = "select count(*) from follow where user_id = ? and target_user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId, targetUserId});
    }

    public ProviderSQL countFollowing(Long userId) {
        String sql = "select count(*) from follow where user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId});
    }

    public ProviderSQL countFollowers(Long targetUserId) {
        String sql = "select count(*) from follow where target_user_id = ?";
        return new ProviderSQL(sql, new Object[]{targetUserId});
    }

    public ProviderSQL listFollowing(Long userId, Integer offset, Integer size) {
        String sql = "select u.id, u.username, u.phone, u.image, u.role, u.create_time, u.update_time "
                + "from follow f left join user u on f.target_user_id = u.id "
                + "where f.user_id = ? order by f.create_time desc limit ? offset ?";
        return new ProviderSQL(sql, new Object[]{userId, size, offset});
    }

    public ProviderSQL listFollowers(Long targetUserId, Integer offset, Integer size) {
        String sql = "select u.id, u.username, u.phone, u.image, u.role, u.create_time, u.update_time "
                + "from follow f left join user u on f.user_id = u.id "
                + "where f.target_user_id = ? order by f.create_time desc limit ? offset ?";
        return new ProviderSQL(sql, new Object[]{targetUserId, size, offset});
    }
}
