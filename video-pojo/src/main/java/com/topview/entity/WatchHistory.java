package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity("watch_history")
public class WatchHistory {
    private Long id;

    @Column("user_id")
    private Long userId;

    @Column("video_id")
    private Long videoId;

    @Column("watch_time")
    private LocalDateTime watchTime;

    public WatchHistory() {
    }

    public WatchHistory(Long id, Long userId, Long videoId, LocalDateTime watchTime) {
        this.id = id;
        this.userId = userId;
        this.videoId = videoId;
        this.watchTime = watchTime;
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

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public LocalDateTime getWatchTime() {
        return watchTime;
    }

    public void setWatchTime(LocalDateTime watchTime) {
        this.watchTime = watchTime;
    }

    @Override
    public String toString() {
        return "WatchHistory{id = " + id + ", userId = " + userId + ", videoId = " + videoId + ", watchTime = " + watchTime + "}";
    }
}
