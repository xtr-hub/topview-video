package com.topview.session;

import java.util.List;

import com.topview.binding.MapperMethod;

public interface SqlSession {

    <T> T getMapper(Class<T> clazz);

    void close();

    void commit();

    void rollback();

    <T> T selectOne(MapperMethod mapperMethod, Object... params);

    <T> List<T> selectList(MapperMethod mapperMethod, Object... params);

    int update(MapperMethod mapperMethod, Object... params);

    void closeDataSource();

} 