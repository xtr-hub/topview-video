package com.topview.core;

import com.topview.model.AbstractController;

public interface BeanFactory {
    Object getBean(String name);

    <T> T getBean(Class<T> type);

    AbstractController getController();
}
