package com.topview.model;

import com.topview.annotation.Autowired;
import com.topview.annotation.Bean;
import com.topview.annotation.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class BeanDefinition {
    //beanClass
    private Class<?> beanClass;
    //名字
    private String beanName;
    //依赖的字段对应的类
    private List<Class<?>> fieldClazz;
    //需要代理的方法
    private List<Method> methods;

    public BeanDefinition(Class<?> beanClass) {
        init(beanClass);
    }

    public BeanDefinition() {
    }

    public BeanDefinition(Class<?> beanClass, String beanName, List<Class<?>> fieldClazz, List<Method> methods) {
        this.beanClass = beanClass;
        this.beanName = beanName;
        this.fieldClazz = fieldClazz;
        this.methods = methods;
    }

    public Class<?> getBeanClass() {
        return this.beanClass;
    }

    public void init(Class<?> beanClass) {
        //这里代码顺序千万不能变
        this.beanClass = beanClass;
        this.beanName = beanClass.getSimpleName();
        List<Class<?>> fieldClazz = new ArrayList<>();
        Field[] declaredFields = beanClass.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            declaredField.setAccessible(true);
            if (declaredField.getAnnotation(Autowired.class) != null) {
                fieldClazz.add(declaredField.getClass());
            }
        }
        this.fieldClazz = fieldClazz;
        Method[] methodArray = beanClass.getMethods();
        List<Method> methods = new ArrayList<>();
        for (Method method : methodArray) {
            if (method.getAnnotation(Bean.class) != null) {
                methods.add(method);
            }
        }
        this.methods = methods;
    }

    public List<Class<?>> getFieldClazz() {
        return this.fieldClazz;
    }

    public List<Method> getMethods() {
        return this.methods;
    }

    /**
     * 设置
     * @param beanClass
     */
    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    /**
     * 获取
     * @return beanName
     */
    public String getBeanName() {
        return beanName;
    }

    /**
     * 设置
     * @param beanName
     */
    public void setBeanName(String beanName) {
        this.beanName = beanName;
    }

    /**
     * 设置
     * @param fieldClazz
     */
    public void setFieldClazz(List<Class<?>> fieldClazz) {
        this.fieldClazz = fieldClazz;
    }

    /**
     * 设置
     * @param methods
     */
    public void setMethods(List<Method> methods) {
        this.methods = methods;
    }

    public String toString() {
        return "BeanDefinition{beanClass = " + beanClass + ", beanName = " + beanName + ", fieldClazz = " + fieldClazz + ", methods = " + methods + "}";
    }
}
