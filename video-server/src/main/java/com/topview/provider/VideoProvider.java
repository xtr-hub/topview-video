package com.topview.provider;

import com.topview.annotation.ProviderSQL;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class VideoProvider {

    public ProviderSQL listByIds(List<Long> ids){
        if (ids == null || ids.isEmpty()) {
            return new ProviderSQL("SELECT * FROM video WHERE 1=0", new Object[0]);
        }

        StringBuilder sql = new StringBuilder("SELECT id, video, video_cover, user_id, video_name, video_duration, liked_count, comments_count, status, play_count, collection_count, forward_count, video_size, create_time, update_time ");
        sql.append("FROM video WHERE id IN (");
        StringJoiner sj = new StringJoiner(", ");
        ids.forEach(id -> sj.add("?"));

        sql.append(sj).append(")");
        return new ProviderSQL(sql.toString(), ids.toArray());
    }

    public ProviderSQL listAllPublishedBySort(String sort) {
        String orderBy;
        switch (sort) {
            case "hot":  orderBy = "play_count DESC, id ASC"; break;
            case "like": orderBy = "liked_count DESC, id ASC"; break;
            default:     orderBy = "create_time DESC, id ASC"; break;
        }
        String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1 ORDER BY " + orderBy;
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listAllPublished() {
        String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1 ORDER BY id ASC";
        return new ProviderSQL(sql, new Object[0]);
    }

    public ProviderSQL listVideosNotIn(List<Long> excludeIds, String sort, int limit) {
        if (excludeIds == null || excludeIds.isEmpty()) {
            String sql = "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                    + "liked_count, comments_count, status, play_count, collection_count, "
                    + "forward_count, video_size, create_time, update_time "
                    + "FROM video WHERE status = 1 ORDER BY id ASC LIMIT ?";
            return new ProviderSQL(sql, new Object[]{limit});
        }

        StringBuilder sql = new StringBuilder(
                "SELECT id, video, video_cover, user_id, video_name, video_duration, "
                + "liked_count, comments_count, status, play_count, collection_count, "
                + "forward_count, video_size, create_time, update_time "
                + "FROM video WHERE status = 1 AND id NOT IN (");

        StringJoiner sj = new StringJoiner(", ");
        excludeIds.forEach(id -> sj.add("?"));
        sql.append(sj).append(") ORDER BY id ASC LIMIT ?");

        List<Object> params = new ArrayList<>(excludeIds);
        params.add(limit);
        return new ProviderSQL(sql.toString(), params.toArray());
    }

}
