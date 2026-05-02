package com.topview.provider;

import com.topview.annotation.ProviderSQL;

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

}
