package com.topview;

import com.topview.core.DatabaseManager;
import com.topview.entity.Comment;
import com.topview.mapper.CommentMapper;
import com.topview.session.SqlSessionFactory;

import java.util.ArrayList;

public class CommentMapperTest {

    private static SqlSessionFactory sqlSessionFactory = new SqlSessionFactory();

    public static void main(String[] args) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CommentMapper mapper = sqlSession.getMapper(CommentMapper.class);
            mapper.listByVideoId(15L).forEach(System.out::println);
            ArrayList<Comment> comments = new ArrayList<>();
            Comment comment = new Comment();
            comment.setId(11L);
            comments.add(comment);
            mapper.deleteAll(comments);
        });
    }
}
