package com.topview.mapper;

import com.topview.annotation.*;
import com.topview.entity.Video;
import com.topview.provider.VideoProvider;

import java.util.List;

@Mapper
public interface VideoMapper {
    @Insert("insert into video (video, video_cover, user_id, video_name, video_duration, liked_count, comments_count, status, play_count, collection_count, forward_count, video_size, create_time, update_time) " +
            "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Video newVideo);

    @SelectProvider(type = VideoProvider.class, method = "listByIds")
    List<Video> listByIds(List<Long> missIds);
}
