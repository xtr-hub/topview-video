package com.topview.mapper;

import com.topview.annotation.DeleteProvider;
import com.topview.annotation.InsertProvider;
import com.topview.annotation.Mapper;
import com.topview.annotation.SelectProvider;
import com.topview.entity.Collection;
import com.topview.provider.CollectionProvider;

import java.util.List;

@Mapper
public interface CollectionMapper {

    @DeleteProvider(type = CollectionProvider.class, method = "deleteByVideoId")
    int deleteByVideoId(Long videoId);

    @SelectProvider(type = CollectionProvider.class, method = "listCollectedVideoIds")
    List<Long> listCollectedVideoIds(Long userId);

    @InsertProvider(type = CollectionProvider.class, method = "insert")
    int insert(Collection collection);

    @DeleteProvider(type = CollectionProvider.class, method = "deleteByVideoIdAndUserId")
    int deleteByVideoIdAndUserId(Long videoId, Long userId);

    @SelectProvider(type = CollectionProvider.class, method = "countByUserId")
    long countByUserId(Long userId);

}
