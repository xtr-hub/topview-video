package com.topview.session;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.topview.binding.MapperMethod;
import com.topview.binding.MapperRegistry;
import com.topview.core.DatabaseManager;
import com.topview.core.SqlExecutor;

// 默认的SqlSession，超级委托人，拥有众多功能
public class DefaultSqlSession implements SqlSession {
    // 一个session对应一个connection,保证线程安全
    private Connection connection;
    // 执行sql的执行器
    private SqlExecutor sqlExecutor = new SqlExecutor();
    // Mapper管理
    private MapperRegistry mapperRegistry;

    public DefaultSqlSession() {
        try {
            this.connection = DatabaseManager.getConnection();
            this.connection.setAutoCommit(false);
            this.sqlExecutor = new SqlExecutor();
            this.mapperRegistry = new MapperRegistry();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 获取Mapper
    public <T> T getMapper(Class<T> clazz) {
        return mapperRegistry.getMapper(clazz, this);
    }

    public void close() {
        try {
            DatabaseManager.releaseConnection(connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 提交事务
    public void commit() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.commit();
            }
        } catch (SQLException e) {
            throw new RuntimeException("提交事务失败", e);
        }
    }

    @Override
    public void rollback() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.rollback();
            }
        } catch (SQLException e) {
            throw new RuntimeException("回滚事务失败", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T selectOne(MapperMethod mapperMethod, Object... params) {
        try {
            if (mapperMethod.getSqlCommandType() != MapperMethod.SqlCommandType.SELECT) {
                throw new RuntimeException("当前方法不是查询方法");
            }
            Class<T> resultType = (Class<T>) mapperMethod.getReturnType();
            return sqlExecutor.queryForObject(connection, mapperMethod, params, resultType);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> List<T> selectList(MapperMethod mapperMethod, Object... params) {
        try {
            if (mapperMethod.getSqlCommandType() != MapperMethod.SqlCommandType.SELECT) {
                throw new RuntimeException("当前方法不是查询方法");
            }
            // 提取 List<T> 中的泛型参数类型
            Method method = mapperMethod.getMethod();
            Type genericReturnType = method.getGenericReturnType();
            Class<T> resultType;
            if (genericReturnType instanceof ParameterizedType pt) {
                Type[] typeArgs = pt.getActualTypeArguments();
                if (typeArgs.length > 0 && typeArgs[0] instanceof Class) {
                    resultType = (Class<T>) typeArgs[0];
                } else {
                    resultType = (Class<T>) mapperMethod.getReturnType();
                }
            } else {
                resultType = (Class<T>) mapperMethod.getReturnType();
            }
            java.util.List<T> result = sqlExecutor.queryForList(connection, mapperMethod, params, resultType);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public int update(MapperMethod mapperMethod, Object... params) {
        try {
            MapperMethod.SqlCommandType type = mapperMethod.getSqlCommandType();
            if (type == MapperMethod.SqlCommandType.SELECT) {
                throw new RuntimeException("SELECT 操作不能调用 update 方法");
            }
            if (type == MapperMethod.SqlCommandType.UNKNOWN) {
                throw new RuntimeException("未知的 SQL 命令类型");
            }
            return sqlExecutor.update(connection, mapperMethod, params);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public void closeDataSource() {
       DatabaseManager.closeDataSource();
    }
    
}
