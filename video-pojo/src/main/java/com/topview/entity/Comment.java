package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity
public class Comment {
    private Long id;

    @Column("video_id")
    private Long videoId;

    @Column("user_id")
    private Long userId;

    @Column("content")
    private String content;

    @Column("parent_id")
    private Long parentId;

    @Column("liked_count")
    private Long likedCount = 0L;

    @Column("create_time")
    private LocalDateTime createTime;

    private String username;
    private String userImage;

    public Comment() {
    }

    public Comment(Long id, Long videoId, Long userId, String content, Long parentId, Long likedCount, LocalDateTime createTime, String username, String userImage) {
        this.id = id;
        this.videoId = videoId;
        this.userId = userId;
        this.content = content;
        this.parentId = parentId;
        this.likedCount = likedCount;
        this.createTime = createTime;
        this.username = username;
        this.userImage = userImage;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getLikedCount() {
        return likedCount;
    }

    public void setLikedCount(Long likedCount) {
        this.likedCount = likedCount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String toString() {
        return "Comment{id = " + id + ", videoId = " + videoId + ", userId = " + userId + ", content = " + content + ", parentId = " + parentId + ", likedCount = " + likedCount + ", createTime = " + createTime + ", username = " + username + ", userImage = " + userImage + "}";
    }
}
