package com.topview.core;

public interface ApplicationContext {
    void refresh();

    void close();

    Object getBean(String name);

    <T> T getBean(Class<T> type);
}
