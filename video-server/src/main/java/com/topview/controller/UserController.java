package com.topview.controller;

import com.topview.annotation.*;
import com.topview.dto.UserDTO;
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

    @PutMapping("/info")
    public Result updateUserInfo(@RequestBody("userDTO") UserDTO userDTO){
        return userServer.updateUserInfo(userDTO);
    }
}
