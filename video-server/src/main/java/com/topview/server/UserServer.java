package com.topview.server;

import com.topview.dto.UserDTO;
import com.topview.result.Result;

public interface UserServer {
    Result<String> login(UserDTO userDTO);

    Result sendCode(String phone);
}
