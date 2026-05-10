package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Notification;
import com.topview.mapper.NotificationMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class NotificationMapperImpl implements NotificationMapper {
    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public int insert(Notification notification) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.insert(notification);
        });
    }

    @Override
    public List<Notification> listByIds(List<Long> ids) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.listByIds(ids);
        });
    }

    @Override
    public Long countByUserId(Long userId, String type) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.countByUserId(userId, type);
        });
    }

    @Override
    public Long countUnreadByUserId(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.countUnreadByUserId(userId);
        });
    }

    @Override
    public int markRead(Long notificationId, Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.markRead(notificationId, userId);
        });
    }

    @Override
    public int markAllRead(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.markAllRead(userId);
        });
    }

    @Override
    public Long getLatestIdByUserId(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            NotificationMapper mapper = sqlSession.getMapper(NotificationMapper.class);
            return mapper.getLatestIdByUserId(userId);
        });
    }
}
