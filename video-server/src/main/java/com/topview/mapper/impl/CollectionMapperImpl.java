package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Collection;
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

    @Override
    public int insert(Collection collection) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CollectionMapper mapper = sqlSession.getMapper(CollectionMapper.class);
            return mapper.insert(collection);
        });
    }

    @Override
    public int deleteByVideoIdAndUserId(Long videoId, Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CollectionMapper mapper = sqlSession.getMapper(CollectionMapper.class);
            return mapper.deleteByVideoIdAndUserId(videoId, userId);
        });
    }

    @Override
    public long countByUserId(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CollectionMapper mapper = sqlSession.getMapper(CollectionMapper.class);
            return mapper.countByUserId(userId);
        });
    }
}
