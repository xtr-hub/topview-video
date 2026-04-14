package com.topview.core.impl;

import com.topview.annotation.*;
import com.topview.core.BeanFactory;
import com.topview.model.AbstractController;
import com.topview.model.BeanDefinition;
import com.topview.model.HttpUrl;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class DefaultListableBeanFactory implements BeanFactory {
    //核心中的核心，管理所有Bean类的大手子
    private final Map<String, BeanDefinition> beanDefinitionMap;
    //单例缓存,用于存放已经实例化的对象
    private final Map<String, Object> singletonCache = new HashMap<>();
    //创建流程中的bean,防止循环依赖
    private final Set<String> creatingBeans = new HashSet<>();
    //存Controller的BeanDefinition
    private final List<BeanDefinition> controllers;

    public DefaultListableBeanFactory(Map<String, BeanDefinition> beanDefinitionMap, List<BeanDefinition> controllers){
        this.beanDefinitionMap = beanDefinitionMap;
        this.controllers = controllers;
    }

    /**
     * 根据名字获取bean,这个不用遍历效率更高
     */
    public Object getBean(String name){
        if(name == null || name.isEmpty()) {
            return null;
        }

        //先看单例缓存中有没有
        if(singletonCache.containsKey(name)) {
            return singletonCache.get(name);
        }
        //进入创建流程
        if(creatingBeans.contains(name)) throw new RuntimeException("循环依赖啦！");
        //加入创建中的bean
        creatingBeans.add(name);
        BeanDefinition beanDefinition = beanDefinitionMap.get(name);
        return getBean(beanDefinition);
    }

    private Object getBean(BeanDefinition beanDefinition) {
        if(beanDefinition == null) return null;
        String name = beanDefinition.getBeanName();
        if(name == null || name.isEmpty()) {
            return null;
        }

        try {
            Object object = beanDefinition.getBeanClass().getDeclaredConstructor().newInstance();
            //如果有需要处理的方法或字段就进行特殊处理
            //检查Autowired
            if(!beanDefinition.getAutowiredFields().isEmpty()){
                autowired(object, beanDefinition);//!!!!
            }
            singletonCache.put(name, object);
            return object;
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }finally {
            //移出创建区
            creatingBeans.remove(name);
        }
    }

    /**
     * 创建所有需要的类的单例缓存
     */
    public void preInstantiateSingletons(){
        //遍历注册表
        for (Map.Entry<String, BeanDefinition> stringBeanDefinitionEntry : beanDefinitionMap.entrySet()) {
            getBean(stringBeanDefinitionEntry.getValue());
        }
    }

    /**
     * 依赖注入,这里有可能导致无限递归，小心！
     */
    public boolean autowired(Object object, BeanDefinition beanDefinition){
        if(object == null || beanDefinition == null) {
            return false;
        }

        List<Field> fieldClazz = beanDefinition.getAutowiredFields();
        if (fieldClazz == null || fieldClazz.isEmpty()) return true;
        for (Field field : fieldClazz) {
            //注意，field.getName()返回的是字段变量名而非类型名称
            Object dependency = getBean(field.getType().getSimpleName());//递归点
            if(dependency != null){
                field.setAccessible(true);
                try {
                    field.set(object, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return true;
    }

    /**
     * 根据类型获取
     */
    @Override
    public <T> T getBean(Class<T> type) {
        if(type == null) {
            return null;
        }

        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            BeanDefinition beanDefinition = entry.getValue();
            if(beanDefinition != null && beanDefinition.getBeanClass() != null) {
                if(type.isAssignableFrom(beanDefinition.getBeanClass())) {
                    return type.cast(getBean(entry.getKey()));
                }
            }
        }
        return null;
    }

    /**
     * 获取Controller总集类
     */
    @Override
    public AbstractController getController() {

        Map<HttpUrl, Method> proxyMethod = new HashMap<>();
        Set<Object> controllers = new HashSet<>();
        for (BeanDefinition beanDefinition : this.controllers) {
            if(beanDefinition == null) {
                throw new IllegalArgumentException("beanDefinition cannot be null");
            }
            if(beanDefinition.getBeanType() != BeanDefinition.BeanType.CONTROLLER)
                throw new IllegalArgumentException("beanType must be CONTROLLER");
            //创建bean对象
            Object controller = getBean(beanDefinition.getBeanName());//这里根据名字创建
            if(controller == null) return new AbstractController();

            //获取url前缀
            String urlPre = beanDefinition.getBeanClass()
                    .getAnnotation(RequestController.class).value()[0];
            Map<Class<? extends Annotation>, List<Method>> annotatedMethods = beanDefinition.getAnnotatedMethods();

            //加入Map中
            putMap(annotatedMethods, urlPre, proxyMethod, PostMapping.class, HttpUrl.Type.POST);
            putMap(annotatedMethods, urlPre, proxyMethod, PutMapping.class, HttpUrl.Type.PUT);
            putMap(annotatedMethods, urlPre, proxyMethod, DeleteMapping.class, HttpUrl.Type.DELETE);
            putMap(annotatedMethods, urlPre, proxyMethod, GetMapping.class, HttpUrl.Type.GET);
        }

        //创建Controller对象
        return new AbstractController(controllers, proxyMethod);

    }

    private static void putMap(Map<Class<? extends Annotation>, List<Method>> annotatedMethods, String urlPre, Map<HttpUrl, Method> proxyMethod, Class<? extends Annotation> mappingClass, HttpUrl.Type type) {
        for (Method method : annotatedMethods.getOrDefault(mappingClass, new ArrayList<>())) {
            Annotation annotation = method.getAnnotation(mappingClass);
            if (annotation != null) {
                try {
                    //通过反射获取value属性
                    Method valueMethod = mappingClass.getMethod("value");
                    String[] values = (String[]) valueMethod.invoke(annotation);
                            
                    if (values != null && values.length > 0) {
                        String url = urlPre + values[0];
                        HttpUrl httpUrl = new HttpUrl(url, type);
                        proxyMethod.put(httpUrl, method);
                    }
                } catch (Exception e) {
                    System.err.println("Failed to process mapping annotation: " + mappingClass.getSimpleName() + ", error: " + e.getMessage());
                }
            }
        }
    }

    public String toString() {
        return "DefaultListableBeanFactory{beanDefinitionMap = " + beanDefinitionMap + ", singletonCache = " + singletonCache + ", creatingBeans = " + creatingBeans + "}";
    }

    public Map<String, BeanDefinition> getBeanDefinitionMap() {
        return this.beanDefinitionMap;
    }

    public List<BeanDefinition> getControllers() {
        return controllers;
    }
}
