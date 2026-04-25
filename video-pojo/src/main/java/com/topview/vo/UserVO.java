package com.topview.vo;

import java.time.LocalDateTime;

public class UserVO {

    private Long id;

    private String username;

    private String phone;

    private String image;

    private String avatar = "";

    private int role;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


    public UserVO() {
    }

    public UserVO(Long id, String username, String phone, String image, int role, String avatar, LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.username = username;
        this.phone = phone;
        this.image = image;
        this.role = role;
        this.avatar = avatar;
        this.createTime = createTime;
        this.updateTime = updateTime;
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
     * @return phone
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 设置
     * @param phone
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * 获取
     * @return image
     */
    public String getImage() {
        return image;
    }

    /**
     * 设置
     * @param image
     */
    public void setImage(String image) {
        this.image = image;
    }

    /**
     * 获取
     * @return role
     */
    public int getRole() {
        return role;
    }

    /**
     * 设置
     * @param role
     */
    public void setRole(int role) {
        this.role = role;
    }

    /**
     * 获取
     * @return avatar
     */
    public String getAvatar() {
        return avatar;
    }

    /**
     * 设置
     * @param avatar
     */
    public void setAvatar(String avatar) {
        this.avatar = avatar;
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

    public String toString() {
        return "UserVO{id = " + id + ", username = " + username + ", phone = " + phone + ", image = " + image + ", role = " + role + ", avatar = " + avatar + ", createTime = " + createTime + ", updateTime = " + updateTime + "}";
    }
}
