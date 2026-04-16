package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Mapper;
import com.topview.core.DatabaseManager;
import com.topview.entity.User;
import com.topview.mapper.UserMapper;
import com.topview.session.SqlSessionFactory;

@Mapper
public class UserMapperImpl implements UserMapper {

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public void insert(User user) {
        DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            mapper.insert(user);
        });
    }
}
