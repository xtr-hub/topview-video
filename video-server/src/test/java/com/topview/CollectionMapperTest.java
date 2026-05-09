package com.topview;

import com.topview.core.DatabaseManager;
import com.topview.mapper.CollectionMapper;
import com.topview.session.SqlSessionFactory;

public class CollectionMapperTest {
    private static SqlSessionFactory sqlSessionFactory = new SqlSessionFactory();
    public static void main(String[] args) {
        DatabaseManager.executeWithSession(sqlSessionFactory, sqlSession -> {
            CollectionMapper mapper = sqlSession.getMapper(CollectionMapper.class);
            mapper.deleteByVideoId(10L);
        });
    }
}
