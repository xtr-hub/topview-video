package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Video;
import com.topview.mapper.VideoMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class VideoMapperImpl implements VideoMapper {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;
    @Override
    public void insert(Video newVideo) {
        DatabaseManager.executeWithSession(sqlSessionFactory,session ->{
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            mapper.insert(newVideo);
        });
    }

    @Override
    public List<Video> listByIds(List<Long> missIds) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.listByIds(missIds);
        });
    }
}
