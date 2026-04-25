package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity
public class Video {
    private Long id;

    @Column("video")
    private String video;

    @Column("video_cover")
    private String videoCover;

    @Column("user_id")
    private Long userId;

    @Column("video_name")
    private String videoName;

    @Column("video_duration")
    private Integer videoDuration;

    @Column("liked_count")
    private Long likedCount = 0L;

    @Column("comments_count")
    private Long commentsCount = 0L;

    @Column("status")
    private Byte status = 0;

    @Column("play_count")
    private Long playCount = 0L;

    @Column("collection_count")
    private Long collectionCount = 0L;

    @Column("forward_count")
    private Long forwardCount = 0L;

    @Column("video_size")
    private Long videoSize;

    @Column("create_time")
    private LocalDateTime createTime;

    @Column("update_time")
    private LocalDateTime updateTime;

    private String username;

    private String userImage;

    private Boolean isLike;

    private Boolean isCollected;

    public Video() {
    }

    public Video(Long id, String video, String videoCover, Long userId, String videoName, Integer videoDuration, Long likedCount, Long commentsCount, Byte status, Long playCount, Long collectionCount, Long forwardCount, Long videoSize, LocalDateTime createTime, LocalDateTime updateTime, String username, String userImage, Boolean isLike, Boolean isCollected) {
        this.id = id;
        this.video = video;
        this.videoCover = videoCover;
        this.userId = userId;
        this.videoName = videoName;
        this.videoDuration = videoDuration;
        this.likedCount = likedCount;
        this.commentsCount = commentsCount;
        this.status = status;
        this.playCount = playCount;
        this.collectionCount = collectionCount;
        this.forwardCount = forwardCount;
        this.videoSize = videoSize;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.username = username;
        this.userImage = userImage;
        this.isLike = isLike;
        this.isCollected = isCollected;
    }

    /**
     * 获取
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取
     * @return video
     */
    public String getVideo() {
        return video;
    }

    /**
     * 设置
     * @param video
     */
    public void setVideo(String video) {
        this.video = video;
    }

    /**
     * 获取
     * @return videoCover
     */
    public String getVideoCover() {
        return videoCover;
    }

    /**
     * 设置
     * @param videoCover
     */
    public void setVideoCover(String videoCover) {
        this.videoCover = videoCover;
    }

    /**
     * 获取
     * @return userId
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置
     * @param userId
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取
     * @return videoName
     */
    public String getVideoName() {
        return videoName;
    }

    /**
     * 设置
     * @param videoName
     */
    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }

    /**
     * 获取
     * @return videoDuration
     */
    public Integer getVideoDuration() {
        return videoDuration;
    }

    /**
     * 设置
     * @param videoDuration
     */
    public void setVideoDuration(Integer videoDuration) {
        this.videoDuration = videoDuration;
    }

    /**
     * 获取
     * @return likedCount
     */
    public Long getLikedCount() {
        return likedCount;
    }

    /**
     * 设置
     * @param likedCount
     */
    public void setLikedCount(Long likedCount) {
        this.likedCount = likedCount;
    }

    /**
     * 获取
     * @return commentsCount
     */
    public Long getCommentsCount() {
        return commentsCount;
    }

    /**
     * 设置
     * @param commentsCount
     */
    public void setCommentsCount(Long commentsCount) {
        this.commentsCount = commentsCount;
    }

    /**
     * 获取
     * @return status
     */
    public Byte getStatus() {
        return status;
    }

    /**
     * 设置
     * @param status
     */
    public void setStatus(Byte status) {
        this.status = status;
    }

    /**
     * 获取
     * @return playCount
     */
    public Long getPlayCount() {
        return playCount;
    }

    /**
     * 设置
     * @param playCount
     */
    public void setPlayCount(Long playCount) {
        this.playCount = playCount;
    }

    /**
     * 获取
     * @return collectionCount
     */
    public Long getCollectionCount() {
        return collectionCount;
    }

    /**
     * 设置
     * @param collectionCount
     */
    public void setCollectionCount(Long collectionCount) {
        this.collectionCount = collectionCount;
    }

    /**
     * 获取
     * @return forwardCount
     */
    public Long getForwardCount() {
        return forwardCount;
    }

    /**
     * 设置
     * @param forwardCount
     */
    public void setForwardCount(Long forwardCount) {
        this.forwardCount = forwardCount;
    }

    /**
     * 获取
     * @return videoSize
     */
    public Long getVideoSize() {
        return videoSize;
    }

    /**
     * 设置
     * @param videoSize
     */
    public void setVideoSize(Long videoSize) {
        this.videoSize = videoSize;
    }

    /**
     * 获取
     * @return createTime
     */
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    /**
     * 设置
     * @param createTime
     */
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取
     * @return updateTime
     */
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置
     * @param updateTime
     */
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置
     * @param username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取
     * @return userImage
     */
    public String getUserImage() {
        return userImage;
    }

    /**
     * 设置
     * @param userImage
     */
    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    /**
     * 获取
     * @return isLike
     */
    public Boolean getIsLike() {
        return isLike;
    }

    /**
     * 设置
     * @param isLike
     */
    public void setIsLike(Boolean isLike) {
        this.isLike = isLike;
    }

    /**
     * 获取
     * @return isCollected
     */
    public Boolean getIsCollected() {
        return isCollected;
    }

    /**
     * 设置
     * @param isCollected
     */
    public void setIsCollected(Boolean isCollected) {
        this.isCollected = isCollected;
    }

    public String toString() {
        return "Video{id = " + id + ", video = " + video + ", videoCover = " + videoCover + ", userId = " + userId + ", videoName = " + videoName + ", videoDuration = " + videoDuration + ", likedCount = " + likedCount + ", commentsCount = " + commentsCount + ", status = " + status + ", playCount = " + playCount + ", collectionCount = " + collectionCount + ", forwardCount = " + forwardCount + ", videoSize = " + videoSize + ", createTime = " + createTime + ", updateTime = " + updateTime + ", username = " + username + ", userImage = " + userImage + ", isLike = " + isLike + ", isCollected = " + isCollected + "}";
    }
}
