package com.topview.core.impl;

import com.topview.annotation.*;
import com.topview.core.BeanFactory;
import com.topview.model.AbstractController;
import com.topview.model.BeanDefinition;
import com.topview.model.HttpUrl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.*;

public class DefaultListableBeanFactory implements BeanFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(DefaultListableBeanFactory.class);
    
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
    //存Task方法
    private final Map<BeanDefinition, List<Method>> taskMethods;

    public DefaultListableBeanFactory(Map<String, BeanDefinition> beanDefinitionMap, List<BeanDefinition> controllers, List<BeanDefinition> filters, Map<BeanDefinition, List<Method>> taskMethods){
        this.taskMethods = taskMethods;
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
            logger.debug("从缓存中获取Bean: {}", name);
            return singletonCache.get(name);
        }
        //进入创建流程
        if(creatingBeans.contains(name)) {
            logger.error("检测到循环依赖: {}", name);
            throw new RuntimeException("循环依赖啦！");
        }
        //加入创建中的bean
        creatingBeans.add(name);
        logger.debug("开始创建Bean: {}", name);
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
            logger.debug("实例化Bean: {}, 类型: {}", name, beanDefinition.getBeanClass().getName());
            Object object = beanDefinition.getBeanClass().getDeclaredConstructor().newInstance();
            //如果有需要处理的方法或字段就进行特殊处理
            //检查Autowired
            if(!beanDefinition.getAutowiredFields().isEmpty()){
                logger.debug("为Bean {} 注入依赖，共 {} 个字段", name, beanDefinition.getAutowiredFields().size());
                autowired(object, beanDefinition);//!!!!
            }
            //检查bean
            if(beanDefinition.getBeanType().equals(BeanDefinition.BeanType.CONFIG)){
                logger.debug("处理配置类Bean: {}", name);
                createBean(beanDefinition, object);
            }
            singletonCache.put(name, object);
            logger.debug("Bean创建完成并放入缓存: {}", name);
            return object;
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            logger.error("创建Bean失败: {}", name, e);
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
            Object[] args = resolveBeanMethodArgs(parameters);
            logger.debug("执行@Bean方法: {}", method.getName());
            Object configBean = method.invoke(object, args);
            if(configBean == null) {
                logger.warn("@Bean注解的方法没有正确装配: {}", method.getName());
            }
            if (configBean != null) {
                singletonCache.put(configBean.getClass().getSimpleName(), configBean);
                logger.debug("@Bean创建的Bean已缓存: {}", configBean.getClass().getSimpleName());
            }
        }
    }

    /**
     * 解析@Bean方法的参数，通过getBean()获取对应的依赖
     */
    private Object[] resolveBeanMethodArgs(Parameter[] parameters) {
        if (parameters == null || parameters.length == 0) return null;
        Object[] args = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            Class<?> paramType = parameters[i].getType();
            args[i] = getBean(paramType);
            if (args[i] == null) {
                throw new IllegalArgumentException("无法解析 @Bean 方法参数: " + paramType.getSimpleName());
            }
        }
        return args;
    }

    /**
     * 对 CONFIG Bean 进行拓扑排序，确保依赖关系正确的处理顺序。
     * 扫描 @Bean 方法参数类型，如果该类型由另一个 CONFIG Bean 的 @Bean 提供，则产生依赖。
     */
    private List<BeanDefinition> sortConfigBeans() {
        // 收集所有 CONFIG bean
        List<BeanDefinition> configBeans = new ArrayList<>();
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            if (entry.getValue().getBeanType() == BeanDefinition.BeanType.CONFIG) {
                configBeans.add(entry.getValue());
            }
        }

        // 建立 "返回值类型 -> CONFIG bean名" 映射
        Map<Class<?>, String> typeToConfig = new HashMap<>();
        for (BeanDefinition config : configBeans) {
            for (Method method : config.getAnnotatedMethods().getOrDefault(Bean.class, Collections.emptyList())) {
                typeToConfig.put(method.getReturnType(), config.getBeanName());
            }
        }
        logger.debug("@Bean提供的类型: {}", typeToConfig.values());

        //构建依赖图
        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, BeanDefinition> nameToDef = new HashMap<>();
        for (BeanDefinition config : configBeans) {
            Set<String> deps = new HashSet<>();
            for (Method method : config.getAnnotatedMethods().getOrDefault(Bean.class, Collections.emptyList())) {
                for (Parameter param : method.getParameters()) {
                    String provider = typeToConfig.get(param.getType());
                    if (provider != null && !provider.equals(config.getBeanName())) {
                        deps.add(provider);
                    }
                }
            }
            graph.put(config.getBeanName(), deps);
            nameToDef.put(config.getBeanName(), config);
            logger.debug("CONFIG {} 的依赖: {}", config.getBeanName(), deps);
        }

        //Kahn算法拓扑排序
        Map<String, Integer> inDegree = new HashMap<>();
        for (String node : graph.keySet()) {
            inDegree.put(node, 0);
        }
        for (String node : graph.keySet()) {
            for (String dep : graph.get(node)) {
                inDegree.put(node, inDegree.getOrDefault(node, 0) + 1);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (String node : nameToDef.keySet()) {
            if (inDegree.getOrDefault(node, 0) == 0) {
                queue.offer(node);
            }
        }

        List<BeanDefinition> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            String node = queue.poll();
            sorted.add(nameToDef.get(node));
            for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
                if (entry.getValue().contains(node)) {
                    int newDegree = inDegree.get(entry.getKey()) - 1;
                    inDegree.put(entry.getKey(), newDegree);
                    if (newDegree == 0) {
                        queue.offer(entry.getKey());
                    }
                }
            }
        }

        if (sorted.size() == graph.size()) {
            logger.debug("CONFIG Bean处理顺序: {}", sorted.stream().map(BeanDefinition::getBeanName).toList());
            return sorted;
        }

        //部分排序成功：已排序的在前，未排序的追加在后
        logger.warn("CONFIG Bean拓扑排序不完整({}/{})，已排序{}在前，其余追加", sorted.size(), graph.size(), sorted.stream().map(BeanDefinition::getBeanName).toList());
        Set<String> sortedNames = new HashSet<>();
        for (BeanDefinition def : sorted) {
            sortedNames.add(def.getBeanName());
        }
        for (Map.Entry<String, BeanDefinition> entry : nameToDef.entrySet()) {
            if (!sortedNames.contains(entry.getKey())) {
                sorted.add(entry.getValue());
            }
        }
        return sorted;
    }

    /**
     * 创建所有需要的类的单例缓存
     */
    public void preInstantiateSingletons(){
        logger.info("===== IOC容器开始预实例化所有单例Bean =====");
        // 先实例化所有配置类确保@Bean方法先执行
        List<BeanDefinition> sortedConfigs = sortConfigBeans();
        logger.info("CONFIG Bean排序结果: {}", sortedConfigs.stream().map(BeanDefinition::getBeanName).toList());
        int configCount = 0;
        for (BeanDefinition beanDefinition : sortedConfigs) {
            logger.info("实例化配置类: {}", beanDefinition.getBeanName());
            getBean(beanDefinition.getBeanName());
            configCount++;
        }
        logger.info("配置类实例化完成: {}个", configCount);
        
        // 再实例化其他 bean
        int otherCount = 0;
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            BeanDefinition beanDefinition = entry.getValue();
            if(beanDefinition != null && beanDefinition.getBeanType() != BeanDefinition.BeanType.CONFIG) {
                logger.info("实例化Bean: {}", entry.getKey());
                getBean(entry.getKey());
                otherCount++;
            }
        }
        logger.info("其他Bean实例化完成: {}个", otherCount);
        logger.info("===== IOC容器预实例化完成 =====");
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
            logger.debug("注入字段: {} 到 {}", field.getName(), object.getClass().getSimpleName());
            Object dependency = getBean(field.getType());//递归点
            if(dependency != null){
                field.setAccessible(true);
                try {
                    field.set(object, dependency);
                    logger.debug("成功注入字段: {}", field.getName());
                } catch (IllegalAccessException e) {
                    logger.error("字段注入失败: {}", field.getName(), e);
                    throw new RuntimeException(e);
                }
            }else{
                logger.warn("{}的依赖注入失败: {}", object.getClass().getSimpleName(), field.getName());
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

    public Map<BeanDefinition, List<Method>> getTaskMethods(){
        return taskMethods;
    }
}
