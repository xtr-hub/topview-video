package com.topview.core.impl;

import com.topview.core.ApplicationContext;
import com.topview.core.BeanFactory;

/**
 * 负责初始化与管理bean
 */
public class AnnotationConfigApplicationContext implements ApplicationContext {

    private BeanFactory beanFactory;
    private Class<?> configClass;

    public AnnotationConfigApplicationContext(Class<?> configClass) {
        this.configClass = configClass;
        refresh();
    }
    @Override
    public void refresh() {
        this.beanFactory = ClassPathBeanDefinitionScanner.scanBean(configClass);
        ((DefaultListableBeanFactory) beanFactory).preInstantiateSingletons();
    }

    @Override
    public void close() {

    }

    @Override
    public Object getBean(String name) {
        return beanFactory.getBean(name);
    }

    @Override
    public <T> T getBean(Class<T> type) {
        return beanFactory.getBean(type);
    }
    
    public BeanFactory getBeanFactory() {
        return beanFactory;
    }

}
