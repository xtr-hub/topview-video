package com.topview.controller;

import com.topview.annotation.Autowired;
import com.topview.annotation.GetMapping;
import com.topview.annotation.RequestController;
import com.topview.result.Result;
import com.topview.server.UserServer;
import com.topview.vo.UserVO;

@RequestController("/api/user")
public class UserController {

    @Autowired
    private UserServer userServer;

    @GetMapping("/info")
    public Result<UserVO> getUserInfo(){
        return userServer.getUserInfo();
    }
}
