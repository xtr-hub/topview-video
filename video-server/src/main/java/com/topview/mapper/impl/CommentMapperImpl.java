package com.topview.mapper.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Component;
import com.topview.core.DatabaseManager;
import com.topview.entity.Comment;
import com.topview.mapper.CommentMapper;
import com.topview.session.SqlSessionFactory;

import java.util.List;

@Component
public class CommentMapperImpl implements CommentMapper {

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Override
    public void insert(Comment comment) {
        DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            mapper.insert(comment);
        });
    }

    @Override
    public List<Comment> listByVideoId(Long videoId, Integer offset, Integer size) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.listByVideoId(videoId, offset, size);
        });
    }

    @Override
    public Long countByVideoId(Long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.countByVideoId(videoId);
        });
    }

    @Override
    public Comment findById(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.findById(id);
        });
    }

    @Override
    public int incrementLikeCount(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.incrementLikeCount(id);
        });
    }

    @Override
    public int decrementLikeCount(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.decrementLikeCount(id);
        });
    }

    @Override
    public int deleteById(Long id) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.deleteById(id);
        });
    }

    @Override
    public int deleteAll(List<Comment> comments) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CommentMapper mapper = sqlSession.getMapper(CommentMapper.class);
            return mapper.deleteAll(comments);
        });
    }

    @Override
    public List<Comment> listByVideoId(Long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper commentMapper = session.getMapper(CommentMapper.class);
            return commentMapper.listByVideoId(videoId);
        });
    }

    @Override
    public int incrementVideoComments(Long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.incrementVideoComments(videoId);
        });
    }

    @Override
    public int decrementVideoComments(Long videoId) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.decrementVideoComments(videoId);
        });
    }

    @Override
    public Long countAllComments() {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.countAllComments();
        });
    }

    @Override
    public List<Comment> listAllComments(Integer offset, Integer size, String keyword) {
        return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
            CommentMapper mapper = session.getMapper(CommentMapper.class);
            return mapper.listAllComments(offset, size, keyword);
        });
    }
}
