package com.topview.dto;

public class UserDTO {

    private String id;

    private String username;

    private String password;

    private String phone;

    private String code;


    public UserDTO() {
    }

    public UserDTO(String username, String password, String phone, String code) {
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.code = code;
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
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置
     * @param password
     */
    public void setPassword(String password) {
        this.password = password;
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
     * @return code
     */
    public String getCode() {
        return code;
    }

    /**
     * 设置
     * @param code
     */
    public void setCode(String code) {
        this.code = code;
    }

    public String toString() {
        return "UserDTO{username = " + username + ", password = " + password + ", phone = " + phone + ", code = " + code + "}";
    }
}
