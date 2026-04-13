package com.topview.model;

import com.topview.annotation.Autowired;
import com.topview.annotation.Bean;
import com.topview.annotation.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class BeanDefinition {
    private Class<?> beanClass;
    private String beanName;
    private List<Field> autowiredFields;
    private List<Method> methods;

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

    public void init(Class<?> beanClass) {
        this.beanClass = beanClass;
        this.beanName = beanClass.getSimpleName();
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

    public List<Method> getMethods() {
        return this.methods;
    }

    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    public String getBeanName() {
        return beanName;
    }

    public void setBeanName(String beanName) {
        this.beanName = beanName;
    }

    public void setAutowiredFields(List<Field> autowiredFields) {
        this.autowiredFields = autowiredFields;
    }

    public void setMethods(List<Method> methods) {
        this.methods = methods;
    }

    public String toString() {
        return "BeanDefinition{beanClass = " + beanClass + ", beanName = " + beanName + ", autowiredFields = " + autowiredFields.size() + ", methods = " + methods + "}";
    }
}
