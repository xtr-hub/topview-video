package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.dto.UserDTO;
import com.topview.entity.User;
import com.topview.mapper.UserMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class UserMapperImpl implements UserMapper {

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    public void insert(User user) {
        DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            mapper.insert(user);
        });
    }

    @Override
    public User getById(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            return mapper.getById(id);
        });
    }

    @Override
    public User getByUsername(String username) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            return mapper.getByUsername(username);
        });
    }

    @Override
    public User getByPhone(String phone) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            return mapper.getByPhone(phone);
        });
    }

    @Override
    public void update(User user) {
        DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            mapper.update(user);
        });
    }

    @Override
    public Long countAllUsers() {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            return mapper.countAllUsers();
        });
    }

    @Override
    public List<User> listAllUsers(Integer offset, Integer size, String keyword) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            UserMapper mapper = session.getMapper(UserMapper.class);
            return mapper.listAllUsers(offset, size, keyword);
        });
    }
}
