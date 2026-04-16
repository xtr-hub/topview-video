package com.topview.controller;

import com.topview.annotation.Autowired;
import com.topview.annotation.PostMapping;
import com.topview.annotation.RequestBody;
import com.topview.annotation.RequestController;
import com.topview.result.Result;
import com.topview.server.UserServer;

@RequestController("/user")
public class UserController {

    @Autowired
    private UserServer userServer;

    @PostMapping("/login")
    public Result<String> login(@RequestBody ){
        return userServer.login();
    }
}
