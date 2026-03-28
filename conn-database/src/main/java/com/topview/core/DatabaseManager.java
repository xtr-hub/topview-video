package com.topview.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

// 数据库管理类，负责数据库的连接、断开、执行SQL语句等
public class DatabaseManager {

    private static final String filePath = "conn-database\\src\\main\\resources\\hikari.properties";
    private static HikariDataSource dataSource;

    static {
        try {
            // 读取配置文件
            FileInputStream fis = new FileInputStream(new File(filePath));
            Properties p = new Properties();
            p.load(fis);
            // 配置连接池
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(p.getProperty("jdbcurl"));
            config.setUsername(p.getProperty("username"));
            config.setPassword(p.getProperty("password"));
            config.setMaximumPoolSize(Integer.parseInt(p.getProperty("maximumPoolSize")));
            config.setMinimumIdle(Integer.parseInt(p.getProperty("minimumIdle")));
            config.setIdleTimeout(Integer.parseInt(p.getProperty("idleTimeout")));
            config.setMaxLifetime(Long.parseLong(p.getProperty("connectionTimeout")));
            config.setValidationTimeout(Long.parseLong(p.getProperty("validationTimeout")));
            //创建链接
            dataSource = new HikariDataSource(config);
        }
        catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    // 从连接池获取连接
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    //关闭连接池
    public static void closeDataSource(){
        if(dataSource != null || !dataSource.isClosed()){
            dataSource.close();
        }
    }

    //释放连接
    public static void releaseConnection(Connection connection) throws SQLException {
        if(connection != null && !connection.isClosed()){
            connection.close();
        }
    }

    // //执行查询
    // public static ResultSet query(String sql, Object... params) throws SQLException {
    //     Connection connection = getConnection();
    //     PreparedStatement statement = connection.prepareStatement(sql);
    //     for(int i = 0; i < params.length; i++){
    //         statement.setObject(i + 1, params[i]);
    //     }
    //     ResultSet resultSet = statement.executeQuery();
    //     return resultSet;
    // }
}
