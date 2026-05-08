package com.topview.vo;

public class AdminStatsVO {
    private Long videoCount;
    private Long userCount;
    private Long commentCount;
    private Long totalPlayCount;

    public Long getVideoCount() { return videoCount; }
    public void setVideoCount(Long videoCount) { this.videoCount = videoCount; }
    public Long getUserCount() { return userCount; }
    public void setUserCount(Long userCount) { this.userCount = userCount; }
    public Long getCommentCount() { return commentCount; }
    public void setCommentCount(Long commentCount) { this.commentCount = commentCount; }
    public Long getTotalPlayCount() { return totalPlayCount; }
    public void setTotalPlayCount(Long totalPlayCount) { this.totalPlayCount = totalPlayCount; }
}
