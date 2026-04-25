package com.topview.mapper;

import com.topview.annotation.Insert;
import com.topview.annotation.Mapper;
import com.topview.annotation.Options;
import com.topview.annotation.Select;
import com.topview.annotation.UpdateProvider;
import com.topview.dto.UserDTO;
import com.topview.entity.User;
import com.topview.provider.UserUpdateProvider;

@Mapper
public interface UserMapper {

    @Insert("insert into user (username, password, phone, image, role, create_time, update_time) " +
            "values (?, ?, ?, ?, ?, ?, ?)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Select("select id, username, password, phone, image, role, create_time, update_time from user where id = ?")
    User getById(Long id);

    @Select("select id, username, password, phone, image, role, create_time, update_time from user where username = ?")
    User getByUsername(String username);

    @Select("select id, username, password, phone, image, role, create_time, update_time from user where phone = ?")
    User getByPhone(String phone);

    @UpdateProvider(type = UserUpdateProvider.class, method = "update")
    void update(UserDTO userDTO);
}
