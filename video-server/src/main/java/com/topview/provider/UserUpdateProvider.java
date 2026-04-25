package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.dto.UserDTO;

public class UserUpdateProvider {

    public ProviderSQL update(UserDTO dto) {
        StringBuilder sql = new StringBuilder("update user set ");
        java.util.List<Object> params = new java.util.ArrayList<>();

        if (dto.getUsername() != null) {
            sql.append("username = ?, ");
            params.add(dto.getUsername());
        }
        if (dto.getPassword() != null) {
            sql.append("password = ?, ");
            params.add(dto.getPassword());
        }
        if (dto.getPhone() != null) {
            sql.append("phone = ?, ");
            params.add(dto.getPhone());
        }
        if (dto.getImage() != null) {
            sql.append("image = ?, ");
            params.add(dto.getImage());
        }

        // 去掉末尾多余的 ", "
        if (params.isEmpty()) {
            throw new IllegalArgumentException("至少需要一个非 null 字段");
        }
        sql.setLength(sql.length() - 2);

        sql.append(" where id = ?");
        params.add(dto.getId());

        return new ProviderSQL(sql.toString(), params.toArray());
    }
}
