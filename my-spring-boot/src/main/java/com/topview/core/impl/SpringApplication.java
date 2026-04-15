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

    public static void run(Class<?> clazz, String[] args, List<? extends Filter> filters){
        if (filters == null) filters = new ArrayList<>();
        AnnotationConfigApplicationContext applicationContext = new AnnotationConfigApplicationContext(clazz);
        DefaultListableBeanFactory beanFactory = (DefaultListableBeanFactory) applicationContext.getBeanFactory();
        
        if (beanFactory == null) {
            return;
        }
        
        startHttpServer(beanFactory, filters);
        System.out.println("启动springboot成功！");
    }

    //启动服务器
    private static void startHttpServer(DefaultListableBeanFactory beanFactory, List<? extends Filter> filters) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8086), 0);
            Map<String, BeanDefinition> beanDefinitions = beanFactory.getBeanDefinitionMap();
            
            for (Map.Entry<String, BeanDefinition> entry : beanDefinitions.entrySet()) {
                BeanDefinition beanDefinition = entry.getValue();
                
                if (beanDefinition.getBeanType() == BeanDefinition.BeanType.CONTROLLER) {
                    AbstractController abstractController = beanFactory.getController();
                    AbstractHandler handler = new AbstractHandler(abstractController);
                    server.createContext("/", handler).getFilters().addAll(filters);//根路径保证能被截取
                }
            }

            server.setExecutor(null);//默认线程池
            server.start();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
