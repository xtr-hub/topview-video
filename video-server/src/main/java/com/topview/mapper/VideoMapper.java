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

    @SelectProvider(type = VideoProvider.class, method = "listAllPublishedBySort")
    List<Video> listAllPublishedBySort(String sort);

    @SelectProvider(type = VideoProvider.class, method = "listAllPublished")
    List<Video> listAllPublished();

    @SelectProvider(type = VideoProvider.class, method = "listVideosNotIn")
    List<Video> listVideosNotIn(List<Long> excludeIds, String sort, int limit);

    @Select("select * from video where id = ?")
    Video getById(long videoId);

    @DeleteProvider(type = VideoProvider.class, method = "deleteById")
    int deleteById(Long id);

    @UpdateProvider(type = VideoProvider.class, method = "update")
    int update(Video video);

    @SelectProvider(type = VideoProvider.class, method = "countAllVideos")
    Long countAllVideos();

    @SelectProvider(type = VideoProvider.class, method = "listAllForAdmin")
    List<Video> listAllForAdmin(Integer offset, Integer size, Byte status, String keyword);

    @SelectProvider(type = VideoProvider.class, method = "listForRecommend")
    List<Video> listForRecommend(List<Long> excludeIds, int offset, int limit);

    //以下为事务型组合方法，需在同一事务内执行
    void deleteVideoWithCascade(Long videoId);

    void updateVideoWithCascade(Video video);

    @UpdateProvider(type = VideoProvider.class, method = "updatePlayCount")
    void updatePlayCount(Long videoId, Integer plusPlayCount);

    @UpdateProvider(type = VideoProvider.class, method = "incrementLikedCount")
    void incrementLikedCount(Long videoId);

    @UpdateProvider(type = VideoProvider.class, method = "decrementLikedCount")
    void decrementLikedCount(Long videoId);

    @UpdateProvider(type = VideoProvider.class, method = "incrementCollectionCount")
    void incrementCollectionCount(Long videoId);

    @UpdateProvider(type = VideoProvider.class, method = "decrementCollectionCount")
    void decrementCollectionCount(Long videoId);

    @SelectProvider(type = VideoProvider.class, method = "listByUserId")
    List<Video> listByUserId(Long userId, Integer offset, Integer size);

    @SelectProvider(type = VideoProvider.class, method = "countByUserId")
    Long countByUserId(Long userId);
}
