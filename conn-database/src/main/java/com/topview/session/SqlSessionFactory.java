package com.topview.session;

public class SqlSessionFactory {

    public SqlSessionFactory() {
    }

    public SqlSession getSqlSession() {
        return new DefaultSqlSession();//构造方法调用DatabaseManager的getConnection然后会在类加载时自动创建连接池
    }

}
