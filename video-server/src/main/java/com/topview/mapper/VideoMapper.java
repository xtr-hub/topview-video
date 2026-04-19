package com.topview.mapper;

import com.topview.annotation.Insert;
import com.topview.annotation.Mapper;
import com.topview.annotation.Options;
import com.topview.entity.Video;

@Mapper
public interface VideoMapper {
    @Insert("insert into video (video, video_cover, user_id, video_name, video_duration, liked_count, comments_count, status, play_count, collection_count, forward_count, video_size, create_time, update_time) " +
            "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Video newVideo);
}
