package com.topview.provider;

import com.topview.annotation.ProviderSQL;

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
}
