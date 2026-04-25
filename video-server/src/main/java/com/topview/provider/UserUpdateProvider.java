package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.dto.UserDTO;
import com.topview.entity.User;

import java.util.ArrayList;
import java.util.List;

public class UserUpdateProvider {

    public ProviderSQL update(User user) {
        StringBuilder sql = new StringBuilder("update user set ");
        List<Object> params = new ArrayList<>();

        if (user.getUsername() != null) {
            sql.append("username = ?, ");
            params.add(user.getUsername());
        }
        if (user.getPassword() != null) {
            sql.append("password = ?, ");
            params.add(user.getPassword());
        }
        if (user.getPhone() != null) {
            sql.append("phone = ?, ");
            params.add(user.getPhone());
        }
        if (user.getImage() != null) {
            sql.append("image = ?, ");
            params.add(user.getImage());
        }

        // 去掉末尾多余的 ", "
        if (params.isEmpty()) {
            throw new IllegalArgumentException("至少需要一个非 null 字段");
        }
        sql.setLength(sql.length() - 2);

        sql.append(" where id = ?");
        params.add(user.getId());

        return new ProviderSQL(sql.toString(), params.toArray());
    }
}
