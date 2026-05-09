package com.topview.core.impl;

import com.topview.annotation.Bean;
import com.topview.annotation.Component;
import com.topview.annotation.Filters;
import com.topview.annotation.Task;
import com.topview.model.BeanDefinition;
import com.topview.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    
    private static final Logger logger = LoggerFactory.getLogger(ClassPathBeanDefinitionScanner.class);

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
        
        logger.info("开始扫描包: {}", clazz.getPackage().getName());
        List<Class<?>> allClass = FileUtil.getAllClass(clazz);
        if(allClass == null || allClass.isEmpty()) {
            logger.warn("未扫描到任何类");
            return new DefaultListableBeanFactory(new HashMap<>(), new ArrayList<>(), new ArrayList<>(), new HashMap<>());
        }
        
        logger.debug("共找到 {} 个类", allClass.size());
        Map<String, BeanDefinition> map = new HashMap<>();
        List<BeanDefinition> controllers = new ArrayList<>();
        List<BeanDefinition> filters = new ArrayList<>();
        Map<BeanDefinition, List<Method>> taskMethods = new HashMap<>();
        int scannedCount = 0;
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
                    if(beanDefinition.getBeanType().equals(BeanDefinition.BeanType.CONTROLLER)) {
                        controllers.add(beanDefinition);
                        logger.debug("扫描到Controller: {}", beanName);
                    }
                    if(beanDefinition.getBeanType().equals(BeanDefinition.BeanType.FILTERS)) {
                        filters.add(beanDefinition);
                        logger.debug("扫描到Filter: {}", beanName);
                    }
                    if(beanDefinition.getMethodsByAnnotation(Task.class) != null){
                        List<Method> methodsByAnnotation = beanDefinition.getMethodsByAnnotation(Task.class);
                        List<Method> methods = taskMethods.getOrDefault(beanDefinition, new ArrayList<>());
                        methods.addAll(methodsByAnnotation);
                        taskMethods.put(beanDefinition, methods);
                    }
                    scannedCount++;
                }
            } catch (Exception e) {
                logger.error("创建BeanDefinition失败: {}", aClass.getName(), e);
            }
        }
        logger.info("扫描完成，共识别 {} 个Bean，其中Controller: {}, Filter: {}", scannedCount, controllers.size(), filters.size());
        return new DefaultListableBeanFactory(map, controllers, filters, taskMethods);
    }

    public static void main(String[] args) {
        scanBean(DefaultListableBeanFactory.class);
    }
}
