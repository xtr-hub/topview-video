package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Follow;
import com.topview.entity.User;
import com.topview.mapper.FollowMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class FollowMapperImpl implements FollowMapper {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public int insert(Follow follow) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.insert(follow);
        });
    }

    @Override
    public int deleteByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.deleteByUserIdAndTargetUserId(userId, targetUserId);
        });
    }

    @Override
    public Long existsByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.existsByUserIdAndTargetUserId(userId, targetUserId);
        });
    }

    @Override
    public Long countFollowing(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.countFollowing(userId);
        });
    }

    @Override
    public Long countFollowers(Long targetUserId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.countFollowers(targetUserId);
        });
    }

    @Override
    public List<User> listFollowing(Long userId, Integer offset, Integer size) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.listFollowing(userId, offset, size);
        });
    }

    @Override
    public List<User> listFollowers(Long targetUserId, Integer offset, Integer size) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            FollowMapper mapper = sqlSession.getMapper(FollowMapper.class);
            return mapper.listFollowers(targetUserId, offset, size);
        });
    }
}
