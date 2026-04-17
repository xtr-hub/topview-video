package com.topview.entity;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;

import java.time.LocalDateTime;

@Entity
public class User {
    private Long id;

    @Column("username")
    private String username;

    @Column("password")
    private String password;

    @Column("image")
    private String image;

    @Column("phone")
    private String phone;

    @Column("role")
    private byte role;

    @Column("create_time")
    private LocalDateTime createTime;

    @Column("update_time")
    private LocalDateTime updateTime;


    public User() {
    }

    public User(Long id, String username, String password, String image, byte role, LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.image = image;
        this.role = role;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public User(Long id, String username, String password, String image, String phone, byte role, LocalDateTime createTime, LocalDateTime updateTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.image = image;
        this.phone = phone;
        this.role = role;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    /**
     * 获取
     *
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置
     *
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置
     *
     * @param username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取
     *
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置
     *
     * @param password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取
     *
     * @return image
     */
    public String getImage() {
        return image;
    }

    /**
     * 设置
     *
     * @param image
     */
    public void setImage(String image) {
        this.image = image;
    }

    /**
     * 获取
     *
     * @return role
     */
    public byte getRole() {
        return role;
    }

    /**
     * 设置
     *
     * @param role
     */
    public void setRole(byte role) {
        this.role = role;
    }

    /**
     * 获取
     *
     * @return createTime
     */
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    /**
     * 设置
     *
     * @param createTime
     */
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取
     *
     * @return updateTime
     */
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置
     *
     * @param updateTime
     */
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String toString() {
        return "UserDTO{id = " + id + ", username = " + username + ", password = " + password + ", image = " + image + ", role = " + role + ", createTime = " + createTime + ", updateTime = " + updateTime + "}";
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
}
