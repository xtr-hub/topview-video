package com.topview.core.impl;

import com.topview.core.BeanFactory;
import com.topview.model.BeanDefinition;

import java.util.HashMap;
import java.util.Map;

public class DefaultListableBeanFactory implements BeanFactory {
    //核心中的核心，管理所有Bean类的大手子
    private Map<String, BeanDefinition> springIocMap;
    //单例缓存,用于存放已经实例化的对象
    private Map<String, Object> singletonCache = new HashMap<>();

    public DefaultListableBeanFactory(Map<String, BeanDefinition> springIocMap){
        this.springIocMap = springIocMap;
    }

    public Object getBean(String name){
        return null;
    }

    @Override
    public <T> T getBean(Class<T> type) {
        return null;
    }
}
