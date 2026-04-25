package com.topview.server;

import com.topview.dto.UserDTO;
import com.topview.result.Result;
import com.topview.vo.UserVO;

public interface UserServer {
    Result<String> login(UserDTO userDTO);

    Result sendCode(String phone);

    Result<UserVO> getUserInfo();

    Result updateUserInfo(UserDTO userDTO);
}
