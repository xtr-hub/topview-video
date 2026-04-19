package com.topview.vo;

public class UserVO {

    private Long id;

    private String username;

    private String phone;

    private String image;

    private int role;

    public UserVO() {
    }

    public UserVO(Long id, String username, String phone, String image, int role) {
        this.id = id;
        this.username = username;
        this.phone = phone;
        this.image = image;
        this.role = role;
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

    public String toString() {
        return "UserVO{id = " + id + ", username = " + username + ", phone = " + phone + ", image = " + image + ", role = " + role + "}";
    }
}
