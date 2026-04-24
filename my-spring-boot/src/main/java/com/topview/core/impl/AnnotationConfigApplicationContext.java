package com.topview.core.impl;

import com.topview.core.ApplicationContext;
import com.topview.core.BeanFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 负责初始化与管理bean
 */
public class AnnotationConfigApplicationContext implements ApplicationContext {

    private static final Logger logger = LoggerFactory.getLogger(AnnotationConfigApplicationContext.class);

    private BeanFactory beanFactory;
    private Class<?> configClass;

    public AnnotationConfigApplicationContext(Class<?> configClass) {
        this.configClass = configClass;
        logger.info("初始化应用上下文，配置类: {}", configClass.getName());
        refresh();
    }
    @Override
    public void refresh() {
        logger.info("开始刷新应用上下文");
        this.beanFactory = ClassPathBeanDefinitionScanner.scanBean(configClass);
        logger.info("Bean定义扫描完成，共扫描到 {} 个Bean", ((DefaultListableBeanFactory) beanFactory).getBeanDefinitionMap().size());
        ((DefaultListableBeanFactory) beanFactory).preInstantiateSingletons();
        logger.info("所有单例Bean实例化完成");
    }

    @Override
    public void close() {
        logger.info("关闭应用上下文");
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
