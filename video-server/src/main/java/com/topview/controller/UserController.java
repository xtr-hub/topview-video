package com.topview.controller;

import com.topview.annotation.Autowired;
import com.topview.annotation.PostMapping;
import com.topview.annotation.RequestBody;
import com.topview.annotation.RequestController;
import com.topview.dto.UserDTO;
import com.topview.result.Result;
import com.topview.server.UserServer;

@RequestController("/user")
public class UserController {

    @Autowired
    private UserServer userServer;

    @PostMapping("/login")
    public Result<String> login(@RequestBody UserDTO userDTO) {
        if (userDTO == null || userDTO.getPassword() == null || userDTO.getUsername() == null || userDTO.getPhone() == null || userDTO.getCode() == null)
            return Result.error("请完善信息后进行登录");
        return userServer.login(userDTO);
    }

    @PostMapping("/code")
    public Result sendCode(@RequestBody String phone) {
        return userServer.sendCode(phone);
    }

}
