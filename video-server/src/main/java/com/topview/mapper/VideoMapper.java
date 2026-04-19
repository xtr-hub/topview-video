package com.topview.mapper;

import com.topview.annotation.Insert;
import com.topview.annotation.Mapper;
import com.topview.entity.Video;

@Mapper
public interface VideoMapper {
    @Insert("insert into video ")
    void insert(Video newVideo);
}
