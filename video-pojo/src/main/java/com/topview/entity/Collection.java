package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity("collection")
public class Collection {
    private Long id;

    @Column("video_id")
    private Long videoId;

    @Column("user_id")
    private Long userId;

    @Column("create_time")
    private LocalDateTime createTime;

    public Collection() {
    }

    public Collection(Long id, Long videoId, Long userId, LocalDateTime createTime) {
        this.id = id;
        this.videoId = videoId;
        this.userId = userId;
        this.createTime = createTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Collection{id = " + id + ", videoId = " + videoId + ", userId = " + userId + ", createTime = " + createTime + "}";
    }
}
