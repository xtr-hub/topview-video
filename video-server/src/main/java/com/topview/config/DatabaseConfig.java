package com.topview.config;

import com.topview.annotation.Bean;
import com.topview.annotation.Configuration;
import com.topview.session.SqlSessionFactory;

@Configuration
public class DatabaseConfig {

    @Bean
    public SqlSessionFactory getSqlSessionFactory(){
        return new SqlSessionFactory();
    }
}
