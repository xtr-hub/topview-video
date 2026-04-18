package com.topview.core.impl;

import com.topview.annotation.Bean;
import com.topview.annotation.Component;
import com.topview.annotation.Filters;
import com.topview.model.BeanDefinition;
import com.topview.util.FileUtil;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 扫描组件，封装进BeanDefinition
 */
public class ClassPathBeanDefinitionScanner {

    //检查元注解
    private static boolean hasComponentAnnotation(Class<?> clazz) {
        if (clazz.isAnnotationPresent(Component.class)) {
            return true;
        }
        
        for (Annotation annotation : clazz.getAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(Component.class)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 扫描指定class文件所在所有java文件获取有注解的bean容器管理部分
     */
    public static DefaultListableBeanFactory scanBean(Class<?> clazz){
        if(clazz == null) {
            throw new IllegalArgumentException("clazz cannot be null");
        }
        
        List<Class<?>> allClass = FileUtil.getAllClass(clazz);
        if(allClass == null || allClass.isEmpty()) {
            return new DefaultListableBeanFactory(new HashMap<>(), new ArrayList<>(), new ArrayList<>());
        }
        
        Map<String, BeanDefinition> map = new HashMap<>();
        List<BeanDefinition> controllers = new ArrayList<>();
        List<BeanDefinition> filters = new ArrayList<>();
        for (Class<?> aClass : allClass) {
            if(aClass == null) continue;
            
            // 排除注解类和接口
            if(aClass.isAnnotation() || aClass.isInterface()) {
                continue;
            }
            
            //如果没有Component注释就跳过（支持元注解）
            if(!hasComponentAnnotation(aClass)) continue;
            
            try {
                BeanDefinition beanDefinition = new BeanDefinition(aClass);
                String beanName = beanDefinition.getBeanName();
                if(beanName != null && !beanName.isEmpty()) {
                    map.put(beanName, beanDefinition);
                    if(beanDefinition.getBeanType().equals(BeanDefinition.BeanType.CONTROLLER))
                        controllers.add(beanDefinition);
                    if(beanDefinition.getBeanType().equals(BeanDefinition.BeanType.FILTERS))
                        filters.add(beanDefinition);
                }
            } catch (Exception e) {
                System.err.println("Failed to create BeanDefinition for: " + aClass.getName() + ", error: " + e.getMessage());
            }
        }
        return new DefaultListableBeanFactory(map, controllers, filters);
    }

    public static void main(String[] args) {
        scanBean(DefaultListableBeanFactory.class);
    }
}
