package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity("follow")
public class Follow {
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("target_user_id")
    private Long targetUserId;

    @Column("create_time")
    private LocalDateTime createTime;

    public Follow() {
    }

    public Follow(Long id, Long userId, Long targetUserId, LocalDateTime createTime) {
        this.id = id;
        this.userId = userId;
        this.targetUserId = targetUserId;
        this.createTime = createTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Follow{id = " + id + ", userId = " + userId + ", targetUserId = " + targetUserId + ", createTime = " + createTime + "}";
    }
}
