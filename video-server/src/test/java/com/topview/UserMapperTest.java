package com.topview;

import com.topview.core.DatabaseManager;
import com.topview.entity.User;
import com.topview.mapper.UserMapper;
import com.topview.session.SqlSessionFactory;

import java.time.LocalDateTime;

public class UserMapperTest {

    private static SqlSessionFactory sqlSessionFactory = new SqlSessionFactory();
    public static void main(String[] args) {
        DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            User user = new User();
            user.setUsername("testuser");
            user.setPassword("123456");
            user.setPhone("13680196360");
            user.setImage("http://example.com/avatar.jpg");
            user.setRole((byte) 1);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            mapper.insert(user);
            System.out.println("插入成功，ID: " + user.getId());
        });
    }
}
