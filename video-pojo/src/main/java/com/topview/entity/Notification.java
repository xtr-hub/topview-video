package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity("notification")
public class Notification {
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("type")
    private String type;

    @Column("title")
    private String title;

    @Column("content")
    private String content;

    @Column("video_id")
    private Long videoId;

    @Column("is_read")
    private Byte isRead;

    @Column("create_time")
    private LocalDateTime createTime;

    public Notification() {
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public Byte getIsRead() {
        return isRead;
    }

    public void setIsRead(Byte isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Notification{id = " + id + ", userId = " + userId + ", type = " + type + ", title = " + title + ", content = " + content + ", videoId = " + videoId + ", isRead = " + isRead + ", createTime = " + createTime + "}";
    }
}
