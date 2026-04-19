package com.topview.vo;

import java.time.LocalDateTime;

public class UploadVO {

    private Long id;

    private String video;

    private String videoCover;

    private String videoName;

    private Integer videoDuration;

    private Integer videoSize;

    private Integer status;

    private LocalDateTime createTime;


    public UploadVO() {
    }

    public UploadVO(Long id, String video, String videoCover, String videoName, Integer videoDuration, Integer videoSize, Integer status, LocalDateTime createTime) {
        this.id = id;
        this.video = video;
        this.videoCover = videoCover;
        this.videoName = videoName;
        this.videoDuration = videoDuration;
        this.videoSize = videoSize;
        this.status = status;
        this.createTime = createTime;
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
     * @return videoSize
     */
    public Integer getVideoSize() {
        return videoSize;
    }

    /**
     * 设置
     * @param videoSize
     */
    public void setVideoSize(Integer videoSize) {
        this.videoSize = videoSize;
    }

    /**
     * 获取
     * @return status
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * 设置
     * @param status
     */
    public void setStatus(Integer status) {
        this.status = status;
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

    public String toString() {
        return "UploadVO{id = " + id + ", video = " + video + ", videoCover = " + videoCover + ", videoName = " + videoName + ", videoDuration = " + videoDuration + ", videoSize = " + videoSize + ", status = " + status + ", createTime = " + createTime + "}";
    }
}
