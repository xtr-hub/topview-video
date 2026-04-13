package com.topview.model;

import com.topview.annotation.Autowired;
import com.topview.annotation.Bean;
import com.topview.annotation.RequestController;
import com.topview.annotation.Service;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class BeanDefinition {
    private Class<?> beanClass;
    private String beanName;
    private List<Field> autowiredFields;
    private List<Method> methods;
    private BeanType beantype;

    public BeanDefinition(Class<?> beanClass, String beanName, List<Field> autowiredFields, List<Method> methods, BeanType beantype) {
        this.beanClass = beanClass;
        this.beanName = beanName;
        this.autowiredFields = autowiredFields;
        this.methods = methods;
        this.beantype = beantype;
    }

    /**
     * 获取
     * @return beantype
     */
    public BeanType getBeantype() {
        return beantype;
    }

    /**
     * 设置
     * @param beantype
     */
    public void setBeantype(BeanType beantype) {
        this.beantype = beantype;
    }

    public enum BeanType{
        JAVA_BEAN,
        CONTROLLER,
        SERVER,
        MAPPER
        ;
    }

    public BeanDefinition(Class<?> beanClass) {
        init(beanClass);
    }

    public BeanDefinition() {
    }

    public BeanDefinition(Class<?> beanClass, String beanName, List<Field> autowiredFields, List<Method> methods) {
        this.beanClass = beanClass;
        this.beanName = beanName;
        this.autowiredFields = autowiredFields;
        this.methods = methods;
    }

    public Class<?> getBeanClass() {
        return this.beanClass;
    }

    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    public void init(Class<?> beanClass) {
        this.beanClass = beanClass;
        this.beanName = beanClass.getSimpleName();
            
        // 判断 Bean 类型
        if (beanClass.getAnnotation(RequestController.class) != null) {
            this.beantype = BeanType.CONTROLLER;
        } else if (beanClass.getAnnotation(Service.class) != null) {
            this.beantype = BeanType.SERVER;
        } else {
            this.beantype = BeanType.JAVA_BEAN;
        }
            
        List<Field> autowiredFields = new ArrayList<>();
        Field[] declaredFields = beanClass.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            if (declaredField.getAnnotation(Autowired.class) != null) {
                declaredField.setAccessible(true);
                autowiredFields.add(declaredField);
            }
        }
        this.autowiredFields = autowiredFields;
        Method[] methodArray = beanClass.getMethods();
        List<Method> methods = new ArrayList<>();
        for (Method method : methodArray) {
            if (method.getAnnotation(Bean.class) != null) {
                methods.add(method);
            }
        }
        this.methods = methods;
    }

    public List<Field> getAutowiredFields() {
        return this.autowiredFields;
    }

    public void setAutowiredFields(List<Field> autowiredFields) {
        this.autowiredFields = autowiredFields;
    }

    public List<Method> getMethods() {
        return this.methods;
    }

    public void setMethods(List<Method> methods) {
        this.methods = methods;
    }

    public String getBeanName() {
        return beanName;
    }

    public void setBeanName(String beanName) {
        this.beanName = beanName;
    }

    public String toString() {
        return "BeanDefinition{beanClass = " + beanClass + ", beanName = " + beanName + ", beanType = " + beantype + ", autowiredFields = " + autowiredFields.size() + ", methods = " + methods + "}";
    }
}
