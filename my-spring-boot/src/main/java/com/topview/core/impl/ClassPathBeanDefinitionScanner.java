package com.topview.core.impl;

import com.topview.annotation.Component;
import com.topview.bean.BeanDefinition;
import com.topview.bean.impl.DefaultListableBeanFactory;
import com.topview.util.FileUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 扫描组件，封装进BeanDefinition
 */
public class ClassPathBeanDefinitionScanner {

    /**
     * 扫描指定class文件所在所有java文件获取有注解的bean容器管理部分
     */
    public static DefaultListableBeanFactory scanBean(Class<?> clazz){
        List<Class<?>> allClass = FileUtil.getAllClass(clazz);
        Map<String, BeanDefinition> map = new HashMap<>();
        for (Class<?> aClass : allClass) {
            //如果没有Component注释就跳过
            if(!aClass.isAnnotationPresent(Component.class)) continue;
            BeanDefinition beanDefinition = new BeanDefinition(aClass);
            map.put(beanDefinition.getBeanName(), beanDefinition);
        }
        return new DefaultListableBeanFactory(map);
    }

    public static void main(String[] args) {
        scanBean(BeanDefinition.class);
    }
}
