package com.topview.session;

public interface SqlSession {

    public <T> T getMapper(Class<T> clazz);

    public void close();

    public void commit();
    
} 