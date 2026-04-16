package com.topview.controller;

import com.topview.dto.UserDTO;
import com.topview.annotation.*;
import com.topview.result.Result;
import com.topview.server.UserServer;

@RequestController("/user")
public class UserController {

    @Autowired
    private UserServer userServer;

    @PostMapping("/login")
    public Result<String> login(@RequestBody UserDTO userDTO) {
        return userServer.login(userDTO);
    }

    @PostMapping("/code")
    public Result sendCode(@RequestBody String phone){
        return userServer.sendCode(phone);
    }

}
