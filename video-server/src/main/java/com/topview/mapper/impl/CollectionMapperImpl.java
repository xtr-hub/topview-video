package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.mapper.CollectionMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class CollectionMapperImpl implements CollectionMapper {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;
    @Override
    public int deleteByVideoId(Long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CollectionMapper mapper = sqlSession.getMapper(CollectionMapper.class);
            return mapper.deleteByVideoId(videoId);
        });
    }

    @Override
    public List<Long> listCollectedVideoIds(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CollectionMapper mapper = sqlSession.getMapper(CollectionMapper.class);
            return mapper.listCollectedVideoIds(userId);
        });
    }
}
