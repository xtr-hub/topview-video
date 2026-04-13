package com.topview.core.impl;

import com.topview.core.ApplicationContext;

/**
 * 启动类
 */
public class SpringApplication {

    public static void run(Class<?> clazz, String[] args){
        //创建上下文管理器,同时注册Bean
        ApplicationContext applicationContext = new AnnotationConfigApplicationContext(clazz);

    }

}
