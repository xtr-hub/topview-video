package com.topview.core.impl;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpServer;
import com.topview.hender.AbstractHandler;
import com.topview.model.AbstractController;
import com.topview.model.BeanDefinition;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SpringApplication {

    public static void run(Class<?> clazz, String[] args){
        AnnotationConfigApplicationContext applicationContext = new AnnotationConfigApplicationContext(clazz);
        DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) applicationContext.getBeanFactory();
        
        if (beanFactory == null) {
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
            }
        }
        startHttpServer(beanFactory, filters);
        System.out.println("启动springboot成功！");
    }

    //启动服务器
    private static void startHttpServer(DefaultListableBeanFactory beanFactory, List<? extends Filter> filters) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8086), 0);
            Map<String, BeanDefinition> beanDefinitions = beanFactory.getBeanDefinitionMap();

            boolean hasController = false;
            for (Map.Entry<String, BeanDefinition> entry : beanFactory.getBeanDefinitionMap().entrySet()) {
                if (entry.getValue().getBeanType() == BeanDefinition.BeanType.CONTROLLER) {
                    hasController = true;
                    break;
                }
            }

            //如果有Controller,就会注册Handler
            if (hasController) {
                AbstractController abstractController = beanFactory.getController();
                AbstractHandler handler = new AbstractHandler(abstractController);
                server.createContext("/", handler).getFilters().addAll(filters);
            }

            server.setExecutor(null);
            server.start();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
