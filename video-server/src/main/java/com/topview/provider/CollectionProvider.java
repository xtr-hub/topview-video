package com.topview.provider;

import com.topview.annotation.ProviderSQL;
import com.topview.entity.Collection;

import java.time.LocalDateTime;
import java.util.List;
import java.util.StringJoiner;

public class CollectionProvider {

    public ProviderSQL deleteByVideoId(Long videoId){
        String sql = "delete from collection " +
                "where video_id = ?";
        return new ProviderSQL(sql, videoId);
    }

    public ProviderSQL listCollectedVideoIds(Long userId){
        String sql = "select video_id from collection where user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId});
    }

    public ProviderSQL insert(Collection collection){
        String sql = "insert into collection (video_id, user_id, create_time) values (?, ?, ?)";
        return new ProviderSQL(sql, new Object[]{
            collection.getVideoId(), collection.getUserId(), LocalDateTime.now()
        });
    }

    public ProviderSQL deleteByVideoIdAndUserId(Long videoId, Long userId){
        String sql = "delete from collection where video_id = ? and user_id = ?";
        return new ProviderSQL(sql, new Object[]{videoId, userId});
    }

    public ProviderSQL countByUserId(Long userId){
        String sql = "select count(*) from collection where user_id = ?";
        return new ProviderSQL(sql, new Object[]{userId});
    }
}
