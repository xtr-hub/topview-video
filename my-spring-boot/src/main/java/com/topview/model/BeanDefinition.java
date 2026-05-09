package com.topview.model;

import com.topview.annotation.*;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

public class BeanDefinition {
    private Class<?> beanClass;
    private String beanName;
    private List<Field> autowiredFields;
    private Map<Class<? extends Annotation>, List<Method>> annotatedMethods;
    private BeanType beanType;

    public BeanDefinition(Class<?> beanClass, String beanName, List<Field> autowiredFields, Map<Class<? extends Annotation>, List<Method>> annotatedMethods, BeanType beanType) {
        this.beanClass = beanClass;
        this.beanName = beanName;
        this.autowiredFields = autowiredFields;
        this.annotatedMethods = annotatedMethods;
        this.beanType = beanType;
    }

    public BeanDefinition(Class<?> beanClass) {
        init(beanClass);
    }

    public BeanDefinition() {
    }

    public BeanDefinition(Class<?> beanClass, String beanName, List<Field> autowiredFields) {
        this.beanClass = beanClass;
        this.beanName = beanName;
        this.autowiredFields = autowiredFields;
    }

    /**
     * 获取
     *
     * @return beanType
     */
    public BeanType getBeanType() {
        return beanType;
    }

    /**
     * 设置
     *
     * @param beanType
     */
    public void setBeanType(BeanType beanType) {
        this.beanType = beanType;
    }

    public Class<?> getBeanClass() {
        return this.beanClass;
    }

    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    public void init(Class<?> beanClass) {
        if (beanClass == null) {
            throw new IllegalArgumentException("beanClass cannot be null");
        }

        this.beanClass = beanClass;
        this.beanName = beanClass.getSimpleName();

        //判断 Bean 类型
        if (beanClass.getAnnotation(RequestController.class) != null) {
            this.beanType = BeanType.CONTROLLER;
        } else if (beanClass.getAnnotation(Service.class) != null) {
            this.beanType = BeanType.SERVER;
        } else if (beanClass.getAnnotation(Configuration.class) != null) {
            this.beanType = BeanType.CONFIG;
        } else if (beanClass.getAnnotation(Filters.class) != null) {
            this.beanType = BeanType.FILTERS;
        } else {
            this.beanType = BeanType.JAVA_BEAN;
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

        //初始化注解方法映射表
        this.annotatedMethods = new HashMap<>();
        Method[] allMethods = beanClass.getMethods();
        for (Method method : allMethods) {
            //获取方法上的所有注解
            Annotation[] annotations = method.getAnnotations();
            for (Annotation annotation : annotations) {
                Class<? extends Annotation> annotationType = annotation.annotationType();

                //将方法加入对应注解的列表中
                annotatedMethods.computeIfAbsent(annotationType, k -> new ArrayList<>()).add(method);
            }
        }
    }

    public List<Field> getAutowiredFields() {
        return this.autowiredFields != null ? this.autowiredFields : new ArrayList<>();
    }

    public void setAutowiredFields(List<Field> autowiredFields) {
        this.autowiredFields = autowiredFields;
    }

    /**
     * 获取带有指定注解的所有方法
     *
     * @param annotationType 注解类型
     * @return 方法列表，如果没有则返回空列表
     */
    public List<Method> getMethodsByAnnotation(Class<? extends Annotation> annotationType) {
        if (annotationType == null || annotatedMethods == null) {
            return new ArrayList<>();
        }
        List<Method> methods = annotatedMethods.get(annotationType);
        return methods != null ? methods : new ArrayList<>();
    }

    /**
     * 获取所有注解方法映射表
     *
     * @return 不可修改的映射表副本
     */
    public Map<Class<? extends Annotation>, List<Method>> getAnnotatedMethods() {
        return Collections.unmodifiableMap(annotatedMethods != null ? annotatedMethods : new HashMap<>());
    }

    /**
     * 检查是否包含指定注解的方法
     *
     * @param annotationType 注解类型
     * @return 是否包含
     */
    public boolean hasAnnotatedMethods(Class<? extends Annotation> annotationType) {
        if (annotationType == null || annotatedMethods == null) {
            return false;
        }
        List<Method> methods = annotatedMethods.get(annotationType);
        return methods != null && !methods.isEmpty();
    }

    public String getBeanName() {
        return beanName;
    }

    public void setBeanName(String beanName) {
        this.beanName = beanName;
    }

    public String toString() {
        int autowiredFieldsSize = autowiredFields != null ? autowiredFields.size() : 0;
        int annotatedMethodsCount = annotatedMethods != null ? annotatedMethods.values().stream().mapToInt(List::size).sum() : 0;
        return "BeanDefinition{beanClass = " + beanClass + ", beanName = " + beanName + ", beanType = " + beanType + ", autowiredFields = " + autowiredFieldsSize + ", annotatedMethods = " + annotatedMethodsCount + "}";
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        BeanDefinition that = (BeanDefinition) obj;
        if (!Objects.equals(beanName, that.beanName)) {
            return false;
        }
        if (!Objects.equals(beanClass, that.beanClass)) {
            return false;
        }
        return beanType == that.beanType;
    }

    @Override
    public int hashCode() {
        int result = beanName != null ? beanName.hashCode() : 0;
        result = 31 * result + (beanClass != null ? beanClass.hashCode() : 0);
        result = 31 * result + (beanType != null ? beanType.hashCode() : 0);
        return result;
    }


    public enum BeanType {
        JAVA_BEAN,
        CONTROLLER,
        SERVER,
        MAPPER,
        CONFIG,
        FILTERS;
    }
}
