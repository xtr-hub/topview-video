package com.topview.controller;

import com.topview.annotation.Autowired;
import com.topview.annotation.PostMapping;
import com.topview.annotation.RequestBody;
import com.topview.annotation.RequestController;
import com.topview.dto.UserDTO;
import com.topview.result.Result;
import com.topview.server.UserServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestController("/user")
public class LoginController {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private UserServer userServer;

    @PostMapping("/login")
    public Result<String> login(@RequestBody("userDTO") UserDTO userDTO) {
        logger.info("收到登录请求");
        if (userDTO == null) {
            logger.warn("登录参数为空");
            return Result.error("请完善信息后进行登录");
        }
        Result<String> result = userServer.login(userDTO);
        logger.info("登录处理完成: {}", result.getCode() == 1 ? "成功" : "失败 - " + result.getMsg());
        return result;
    }

    @PostMapping("/code")
    public Result sendCode(@RequestBody("phone") String phone) {
        logger.info("收到发送验证码请求，手机号: {}", phone != null ? phone.substring(0, 3) + "****" : "null");
        Result result = userServer.sendCode(phone);
        logger.info("验证码发送处理完成: {}", result.getCode() == 1 ? "成功" : "失败 - " + result.getMsg());
        return result;
    }

}
