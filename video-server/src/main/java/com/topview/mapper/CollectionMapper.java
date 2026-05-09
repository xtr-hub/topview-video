package com.topview.mapper;

import com.topview.annotation.DeleteProvider;
import com.topview.annotation.Mapper;
import com.topview.annotation.SelectProvider;
import com.topview.provider.CollectionProvider;

import java.util.List;

@Mapper
public interface CollectionMapper {

    @DeleteProvider(type = CollectionProvider.class, method = "deleteByVideoId")
    int deleteByVideoId(Long videoId);

    @SelectProvider(type = CollectionProvider.class, method = "listCollectedVideoIds")
    List<Long> listCollectedVideoIds(Long userId);

}
