package com.topview.controller;

import com.topview.annotation.Autowired;
import com.topview.annotation.GetMapping;
import com.topview.annotation.RequestController;
import com.topview.result.Result;
import com.topview.server.UserServer;
import com.topview.vo.UserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestController("/api/user")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserServer userServer;

    @GetMapping("/info")
    public Result<UserVO> getUserInfo(){
        logger.info("收到获取用户信息请求");
        Result<UserVO> result = userServer.getUserInfo();
        logger.info("获取用户信息处理完成: {}", result.getCode() == 1 ? "成功" : "失败 - " + result.getMsg());
        return result;
    }
}
