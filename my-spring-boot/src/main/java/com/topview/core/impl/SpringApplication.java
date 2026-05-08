package com.topview.core.impl;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpServer;
import com.topview.fliter.RouteFilter;
import com.topview.hender.AbstractHandler;
import com.topview.hender.StaticResourceHandler;
import com.topview.model.AbstractController;
import com.topview.model.BeanDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SpringApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(SpringApplication.class);

    public static void run(Class<?> clazz, String[] args){
        logger.info("启动Spring应用");
        AnnotationConfigApplicationContext applicationContext = new AnnotationConfigApplicationContext(clazz);
        DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) applicationContext.getBeanFactory();
        
        if (beanFactory == null) {
            logger.error("BeanFactory初始化失败");
            return;
        }

        //这里获取filters
        List<BeanDefinition> beanFilters = beanFactory.getFilters();
        List<Filter> filters = new ArrayList<>();
        for (BeanDefinition beanFilter : beanFilters) {
            Object bean = applicationContext.getBean(beanFilter.getBeanName());
            if(bean == null) continue;
            if(bean instanceof Filter) {
                filters.add((Filter) bean);
                logger.info("注册Filter: {}", bean.getClass().getName());
            }
        }
        startHttpServer(beanFactory, filters);
        logger.info("Spring应用启动成功");
    }

    //启动服务器
    private static void startHttpServer(DefaultListableBeanFactory beanFactory, List<? extends Filter> filters) {
        try {
            logger.info("正在启动HTTP服务器，端口: 8086");
            HttpServer server = HttpServer.create(new InetSocketAddress(8086), 0);
            Map<String, BeanDefinition> beanDefinitions = beanFactory.getBeanDefinitionMap();

            boolean hasController = false;
            for (Map.Entry<String, BeanDefinition> entry : beanFactory.getBeanDefinitionMap().entrySet()) {
                if (entry.getValue().getBeanType() == BeanDefinition.BeanType.CONTROLLER) {
                    hasController = true;
                    break;
                }
            }

            // 注册静态资源处理器（不经过 Filter 链）
            server.createContext("/uploads", new StaticResourceHandler("uploads"));
            server.createContext("/static", new StaticResourceHandler("uploads"));
            server.createContext("/image", new StaticResourceHandler("uploads/image"));
            logger.info("静态资源处理器已注册: /uploads/*, /static/*, /image/*");

            //如果有Controller,就会注册Handler
            if (hasController) {
                logger.info("检测到Controller，注册HTTP处理器");
                AbstractController abstractController = beanFactory.getController();
                AbstractHandler handler = new AbstractHandler(abstractController);
                var context = server.createContext("/", handler);
                context.getFilters().add(new RouteFilter(abstractController));
                context.getFilters().addAll(filters);
                logger.info("HTTP处理器注册完成");
            } else {
                logger.warn("未检测到Controller，将不注册HTTP处理器");
            }

            server.setExecutor(null);
            server.start();
            logger.info("HTTP服务器已启动，监听端口: 8086");
            
        } catch (IOException e) {
            logger.error("HTTP服务器启动失败", e);
        }
    }

}
