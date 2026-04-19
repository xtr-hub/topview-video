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

    public Video() {
    }

    public Video(Long id, String video, String videoCover, Long userId, String videoName,
                 Integer videoDuration, Long likedCount, Long commentsCount, Byte status,
                 Long playCount, Long collectionCount, Long forwardCount, Long videoSize,
                 LocalDateTime createTime, LocalDateTime updateTime) {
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
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public String getVideoCover() {
        return videoCover;
    }

    public void setVideoCover(String videoCover) {
        this.videoCover = videoCover;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getVideoName() {
        return videoName;
    }

    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }

    public Integer getVideoDuration() {
        return videoDuration;
    }

    public void setVideoDuration(Integer videoDuration) {
        this.videoDuration = videoDuration;
    }

    public Long getLikedCount() {
        return likedCount;
    }

    public void setLikedCount(Long likedCount) {
        this.likedCount = likedCount;
    }

    public Long getCommentsCount() {
        return commentsCount;
    }

    public void setCommentsCount(Long commentsCount) {
        this.commentsCount = commentsCount;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }

    public Long getPlayCount() {
        return playCount;
    }

    public void setPlayCount(Long playCount) {
        this.playCount = playCount;
    }

    public Long getCollectionCount() {
        return collectionCount;
    }

    public void setCollectionCount(Long collectionCount) {
        this.collectionCount = collectionCount;
    }

    public Long getForwardCount() {
        return forwardCount;
    }

    public void setForwardCount(Long forwardCount) {
        this.forwardCount = forwardCount;
    }

    public Long getVideoSize() {
        return videoSize;
    }

    public void setVideoSize(Long videoSize) {
        this.videoSize = videoSize;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String toString() {
        return "Video{id = " + id + ", video = " + video + ", videoCover = " + videoCover +
               ", userId = " + userId + ", videoName = " + videoName + ", videoDuration = " +
               videoDuration + ", likedCount = " + likedCount + ", commentsCount = " +
               commentsCount + ", status = " + status + ", playCount = " + playCount +
               ", collectionCount = " + collectionCount + ", forwardCount = " + forwardCount +
               ", videoSize = " + videoSize + ", createTime = " + createTime +
               ", updateTime = " + updateTime + "}";
    }
}
