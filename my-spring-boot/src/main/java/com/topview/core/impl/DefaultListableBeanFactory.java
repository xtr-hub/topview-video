package com.topview.core.impl;

import com.topview.core.BeanFactory;
import com.topview.model.BeanDefinition;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class DefaultListableBeanFactory implements BeanFactory {
    //核心中的核心，管理所有Bean类的大手子
    private final Map<String, BeanDefinition> beanDefinitionMap;
    //单例缓存,用于存放已经实例化的对象
    private final Map<String, Object> singletonCache = new HashMap<>();
    //创建流程中的bean,防止循环依赖
    private final Set<String> creatingBeans = new HashSet<>();

    public DefaultListableBeanFactory(Map<String, BeanDefinition> beanDefinitionMap){
        this.beanDefinitionMap = beanDefinitionMap;
    }

    /**
     * 根据名字获取bean,这个不用遍历效率更高
     */
    public Object getBean(String name){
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
        String name = beanDefinition.getBeanName();
        if(beanDefinition == null) return null;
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
        List<Field> fieldClazz = beanDefinition.getAutowiredFields();
        if (fieldClazz.isEmpty()) return true;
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
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            if(type.isAssignableFrom(entry.getValue().getBeanClass())) {
                return type.cast(getBean(entry.getKey()));
            }
        }
        return null;
    }
}
