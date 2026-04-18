package com.topview.core.impl;

import com.topview.annotation.*;
import com.topview.core.BeanFactory;
import com.topview.model.AbstractController;
import com.topview.model.BeanDefinition;
import com.topview.model.HttpUrl;

import java.lang.annotation.Annotation;
import java.lang.reflect.*;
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
    //存Filters
    private final List<BeanDefinition> filters;

    public DefaultListableBeanFactory(Map<String, BeanDefinition> beanDefinitionMap, List<BeanDefinition> controllers, List<BeanDefinition> filters){
        this.beanDefinitionMap = beanDefinitionMap;
        this.controllers = controllers;
        this.filters = filters;
    }

    /**
     * 根据名字获取bean,这个不用遍历效率更高,但是代价是不能注入接口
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
            //检查bean
            if(beanDefinition.getBeanType().equals(BeanDefinition.BeanType.CONFIG)){
                createBean(beanDefinition, object);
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

    private void createBean(BeanDefinition beanDefinition, Object object) throws IllegalAccessException, InvocationTargetException {
        //获取@bean注释的方法
        List<Method> beanMethod = beanDefinition.getAnnotatedMethods().getOrDefault(Bean.class, new ArrayList<>());
        for (Method method : beanMethod) {
            Parameter[] parameters = method.getParameters();
            if(parameters.length > 0)
                throw new IllegalArgumentException("@Bean注解的方法不支持参数传递");
            if(Modifier.isStatic(method.getModifiers()))
                throw new IllegalAccessException("@Bean注解的方法不能是静态方法");
            Object configBean = method.invoke(object);
            if(configBean == null) System.err.println("@Bean注解的方法没有正确装配");
            if (configBean != null) {
                singletonCache.put(configBean.getClass().getSimpleName(), configBean);//坑！getSimpleName()会返回实现类类名，而不是接口类名
            }
        }
    }

    /**
     * 创建所有需要的类的单例缓存
     */
    public void preInstantiateSingletons(){
        //先实例化所有配置类确保@Bean方法先执行，必须这么做！因为如果其他类依赖这个东西，又因为注册表没有这个，那就无法正常注入！
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            BeanDefinition beanDefinition = entry.getValue();
            if(beanDefinition != null && beanDefinition.getBeanType() == BeanDefinition.BeanType.CONFIG) {
                getBean(entry.getKey());
            }
        }
        
        // 再实例化其他 bean
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            BeanDefinition beanDefinition = entry.getValue();
            if(beanDefinition != null && beanDefinition.getBeanType() != BeanDefinition.BeanType.CONFIG) {
                getBean(entry.getKey());
            }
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
            Object dependency = getBean(field.getType());//递归点
            if(dependency != null){
                field.setAccessible(true);
                try {
                    field.set(object, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }else{
                System.err.println(object.getClass().getSimpleName() + "的某个依赖没有成功注入");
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
                //这里的isAssignableFrom会看是不是实现类，然后返回实现类
                if(type.isAssignableFrom(beanDefinition.getBeanClass())) {
                    return type.cast(getBean(entry.getKey()));
                }
            }
        }

        //先从singletonCache中查找（支持@Bean方法创建的 bean）
        for (Map.Entry<String, Object> entry : singletonCache.entrySet()) {
            Object bean = entry.getValue();
            if(bean != null && type.isAssignableFrom(bean.getClass())) {
                return type.cast(bean);
            }
        }

        return null;
    }

    /**
     * 获取Controller总集类
     */
    @Override
    public AbstractController getController() {
        AbstractController abstractController = new AbstractController();
        
        for (BeanDefinition beanDefinition : this.controllers) {
            if(beanDefinition == null) {
                throw new IllegalArgumentException("beanDefinition cannot be null");
            }
            if(beanDefinition.getBeanType() != BeanDefinition.BeanType.CONTROLLER)
                throw new IllegalArgumentException("beanType must be CONTROLLER");
            
            Object controller = getBean(beanDefinition.getBeanClass());
            if(controller == null) continue;
            
            abstractController.putController(beanDefinition.getBeanName(), controller);

            String urlPre = beanDefinition.getBeanClass()
                    .getAnnotation(RequestController.class).value()[0];
            Map<Class<? extends Annotation>, List<Method>> annotatedMethods = beanDefinition.getAnnotatedMethods();
            String controllerName = beanDefinition.getBeanName();

            putMap(annotatedMethods, urlPre, abstractController, controllerName, PostMapping.class, HttpUrl.Type.POST);
            putMap(annotatedMethods, urlPre, abstractController, controllerName, PutMapping.class, HttpUrl.Type.PUT);
            putMap(annotatedMethods, urlPre, abstractController, controllerName, DeleteMapping.class, HttpUrl.Type.DELETE);
            putMap(annotatedMethods, urlPre, abstractController, controllerName, GetMapping.class, HttpUrl.Type.GET);
        }

        return abstractController;
    }

    private static void putMap(Map<Class<? extends Annotation>, List<Method>> annotatedMethods, String urlPre, AbstractController abstractController, String controllerName, Class<? extends Annotation> mappingClass, HttpUrl.Type type) {
        for (Method method : annotatedMethods.getOrDefault(mappingClass, new ArrayList<>())) {
            Annotation annotation = method.getAnnotation(mappingClass);
            if (annotation != null) {
                try {
                    Method valueMethod = mappingClass.getMethod("value");
                    String[] values = (String[]) valueMethod.invoke(annotation);
                            
                    if (values != null && values.length > 0) {
                        String url = urlPre + values[0];
                        HttpUrl httpUrl = new HttpUrl(url, type);
                        System.out.println("已监听url: " + url);
                        abstractController.putMethod(httpUrl, method, controllerName);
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

    public List<BeanDefinition> getFilters() {
        return filters;
    }
}
