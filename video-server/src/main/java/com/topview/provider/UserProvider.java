package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.User;

import java.util.ArrayList;
import java.util.List;

public class UserProvider {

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
        if (user.getRole() != null) {
            sql.append("role = ?, ");
            params.add(user.getRole());
        }

        if (params.isEmpty()) {
            throw new IllegalArgumentException("至少需要一个非 null 字段");
        }
        sql.setLength(sql.length() - 2);

        sql.append(" where id = ?");
        params.add(user.getId());

        return new ProviderSQL(sql.toString(), params.toArray());
    }

    public ProviderSQL countAllUsers() {
        String sql = "SELECT COUNT(*) FROM user";
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listAllUsers(Integer offset, Integer size, String keyword) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, username, phone, image, role, create_time, update_time "
                + "FROM user ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("WHERE username LIKE CONCAT('%', ?, '%') OR phone LIKE CONCAT('%', ?, '%') ");
            params.add(keyword);
            params.add(keyword);
        }

        sql.append("ORDER BY create_time DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add(offset);

        return new ProviderSQL(sql.toString(), params.toArray());
    }
}
