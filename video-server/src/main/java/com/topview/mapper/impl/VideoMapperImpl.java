package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Comment;
import com.topview.entity.Video;
import com.topview.mapper.CollectionMapper;
import com.topview.mapper.CommentMapper;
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

    @Override
    public List<Video> listAllPublishedBySort(String sort) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.listAllPublishedBySort(sort);
        });
    }

    @Override
    public List<Video> listAllPublished() {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.listAllPublished();
        });
    }

    @Override
    public List<Video> listVideosNotIn(List<Long> excludeIds, String sort, int limit) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.listVideosNotIn(excludeIds, sort, limit);
        });
    }

    @Override
    public Video getById(long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.getById(videoId);
        });
    }

    @Override
    public int deleteById(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.deleteById(id);
        });
    }

    @Override
    public int update(Video video) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.update(video);
        });
    }

    @Override
    public Long countAllVideos() {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.countAllVideos();
        });
    }

    @Override
    public List<Video> listAllForAdmin(Integer offset, Integer size, Byte status, String keyword) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            VideoMapper mapper = session.getMapper(VideoMapper.class);
            return mapper.listAllForAdmin(offset, size, status, keyword);
        });
    }

    @Override
    public List<Video> listForRecommend(List<Long> excludeIds, int offset, int limit) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            return mapper.listForRecommend(excludeIds, offset, limit);
        });
    }

    @Override
    public void deleteVideoWithCascade(Long videoId) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            //删除视频
            VideoMapper videoMapper = sqlSession.getMapper(VideoMapper.class);
            videoMapper.deleteById(videoId);
            //删除关联评论
            CommentMapper commentMapper = sqlSession.getMapper(CommentMapper.class);
            List<Comment> comments = commentMapper.listByVideoId(videoId);
            commentMapper.deleteAll(comments);
            //删除关联收藏
            CollectionMapper collectionMapper = sqlSession.getMapper(CollectionMapper.class);
            collectionMapper.deleteByVideoId(videoId);
        });
    }

    @Override
    public void updateVideoWithCascade(Video video) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            mapper.update(video);
        });
    }

    @Override
    public void updatePlayCount(Long videoId, Integer plusPlayCount) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            mapper.updatePlayCount(videoId, plusPlayCount);
        });
    }

    @Override
    public void incrementLikedCount(Long videoId) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            mapper.incrementLikedCount(videoId);
        });
    }

    @Override
    public void decrementLikedCount(Long videoId) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            mapper.decrementLikedCount(videoId);
        });
    }

    @Override
    public void incrementCollectionCount(Long videoId) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            mapper.incrementCollectionCount(videoId);
        });
    }

    @Override
    public void decrementCollectionCount(Long videoId) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            mapper.decrementCollectionCount(videoId);
        });
    }

    @Override
    public List<Video> listByUserId(Long userId, Integer offset, Integer size) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            return mapper.listByUserId(userId, offset, size);
        });
    }

    @Override
    public Long countByUserId(Long userId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            VideoMapper mapper = sqlSession.getMapper(VideoMapper.class);
            return mapper.countByUserId(userId);
        });
    }
}
