package com.topview.mapper;

import com.topview.annotation.Insert;
import com.topview.annotation.Mapper;
import com.topview.annotation.Options;
import com.topview.entity.User;

@Mapper
public interface UserMapper {

    @Insert("insert into user (username, password, phone, image, role, create_time, update_time) " +
            "values (?, ?, ?, ?, ?, ?, ?)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);
}
