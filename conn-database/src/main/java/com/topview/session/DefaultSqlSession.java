package com.topview.session;

import java.sql.Connection;
import java.sql.SQLException;

import com.topview.core.DatabaseManager;

// 默认的SqlSession
public class DefaultSqlSession implements SqlSession {
    //一个session对应一个connection,保证线程安全
    private Connection connection;
    public DefaultSqlSession() {
        try {
            this.connection = DatabaseManager.getConnection();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
    public <T> T getMapper(Class<T> clazz){
        return null;

    }
    public void close() {
        try {
            DatabaseManager.releaseConnection(connection);
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
    //提交事务
    public void commit() {
        try {
            connection.commit();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}
