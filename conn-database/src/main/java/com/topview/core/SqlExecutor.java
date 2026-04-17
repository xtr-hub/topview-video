package com.topview.core;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.topview.annotation.Results;
import com.topview.binding.MapperMethod;
import com.topview.binding.MapperMethod.SqlCommandType;

/**
 * SQL 执行器，负责执行 SQL 语句并将结果映射到 Java 对象
 */
public class SqlExecutor {

    /**
     * 执行查询，返回单个对象
     */
    public <T> T queryForObject(Connection connection, MapperMethod mapperMethod, Object[] params, Class<T> resultType)
            throws SQLException {
        String sql = mapperMethod.getSql();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParameters(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSet(resultSet, resultType, mapperMethod.getResults());
                }
            }
        }
        return null;
    }

    /**
     * 执行查询，返回对象列表
     */
    public <T> List<T> queryForList(Connection connection, MapperMethod mapperMethod, Object[] params,
            Class<T> resultType)
            throws SQLException {
        String sql = mapperMethod.getSql();
        List<T> list = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParameters(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    list.add(mapResultSet(resultSet, resultType, mapperMethod.getResults()));
                }
            }
        }
        return list;
    }

    /**
     * 执行更新操作（INSERT/UPDATE/DELETE）
     */
    public int update(Connection connection, MapperMethod mapperMethod, Object[] params) throws SQLException {
        String sql = mapperMethod.getSql();
        try (PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setParameters(statement, params);
            if (mapperMethod.getSqlCommandType() == SqlCommandType.INSERT && mapperMethod.getOptions() != null) {
                try (ResultSet resultSet = statement.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        Object key = resultSet.getObject(1);
                        // 利用反射赋值给id,这里默认id是第一个参数的字段
                        Field field = params[0].getClass().getDeclaredField("id");
                        field.setAccessible(true);
                        field.set(params[0], key);
                    }
                } catch (NoSuchFieldException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } catch (SecurityException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } catch (IllegalArgumentException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } catch (IllegalAccessException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
            return statement.executeUpdate();
        }
    }

    /**
     * 设置 PreparedStatement 参数
     */
    private void setParameters(PreparedStatement statement, Object[] params) throws SQLException {
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
        }
    }

    /**
     * 将 ResultSet 映射到 Java 对象
     */
    private <T> T mapResultSet(ResultSet resultSet, Class<T> clazz, Results results)
            throws SQLException {
        if (results != null && results.value().length > 0) {
            return mapCustom(resultSet, clazz, results);
        } else {
            return mapDefault(resultSet, clazz);
        }
    }

    /**
     * 默认映射：列名转驼峰后匹配属性名
     */
    private <T> T mapDefault(ResultSet resultSet, Class<T> clazz)
            throws SQLException {
        T object;
        try {
            object = clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("无法创建类 " + clazz.getName() + " 的实例", e);
        }
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();

        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnLabel(i);
            String propertyName = underscoreToCamelCase(columnName);
            try {
                Field field = clazz.getDeclaredField(propertyName);
                field.setAccessible(true);
                Object value = resultSet.getObject(i);
                
                // 类型转换：处理数值类型不匹配的问题
                value = convertValue(value, field.getType());
                
                field.set(object, value);
            } catch (NoSuchFieldException e) {
                try {
                    Field field = clazz.getDeclaredField(columnName);
                    field.setAccessible(true);
                    Object value = resultSet.getObject(i);
                    
                    // 类型转换：处理数值类型不匹配的问题
                    value = convertValue(value, field.getType());
                    
                    field.set(object, value);
                } catch (NoSuchFieldException | IllegalAccessException ex) {
                    // 忽略，数据库列在 Java 类中没有对应属性
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("无法访问字段 '" + propertyName + "'", e);
            }
        }
        return object;
    }

    /**
     * 转换值类型以匹配字段类型
     */
    private Object convertValue(Object value, Class<?> targetType) {
        if (value == null || targetType.isInstance(value)) {
            return value;
        }
        
        // BigInteger -> Long/Integer/Short/Byte
        if (value instanceof java.math.BigInteger) {
            java.math.BigInteger bigInt = (java.math.BigInteger) value;
            if (targetType == Long.class || targetType == long.class) {
                return bigInt.longValue();
            } else if (targetType == Integer.class || targetType == int.class) {
                return bigInt.intValue();
            } else if (targetType == Short.class || targetType == short.class) {
                return bigInt.shortValue();
            } else if (targetType == Byte.class || targetType == byte.class) {
                return bigInt.byteValue();
            }
        }
        
        // BigDecimal -> Double/Float
        if (value instanceof java.math.BigDecimal) {
            java.math.BigDecimal bigDec = (java.math.BigDecimal) value;
            if (targetType == Double.class || targetType == double.class) {
                return bigDec.doubleValue();
            } else if (targetType == Float.class || targetType == float.class) {
                return bigDec.floatValue();
            }
        }
        
        // Number -> 其他数值类型
        if (value instanceof Number) {
            Number number = (Number) value;
            if (targetType == Integer.class || targetType == int.class) {
                return number.intValue();
            } else if (targetType == Long.class || targetType == long.class) {
                return number.longValue();
            } else if (targetType == Float.class || targetType == float.class) {
                return number.floatValue();
            } else if (targetType == Double.class || targetType == double.class) {
                return number.doubleValue();
            } else if (targetType == Short.class || targetType == short.class) {
                return number.shortValue();
            } else if (targetType == Byte.class || targetType == byte.class) {
                return number.byteValue();
            }
        }
        
        return value;
    }

    /**
     * 自定义映射：根据 Results 注解进行映射
     */
    private <T> T mapCustom(ResultSet resultSet, Class<T> clazz, Results results)
            throws SQLException {
        T object;
        try {
            object = clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("无法创建类 " + clazz.getName() + " 的实例", e);
        }

        for (Results.Result result : results.value()) {
            String column = result.column();
            String property = result.property();
            try {
                Field field = clazz.getDeclaredField(property);
                field.setAccessible(true);
                Object value = resultSet.getObject(column);
                field.set(object, value);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // 忽略，配置属性在 Java 类中不存在
            }
        }
        return object;
    }

    /**
     * 下划线转驼峰命名
     */
    private String underscoreToCamelCase(String underscore) {
        StringBuilder result = new StringBuilder();
        String[] parts = underscore.split("_");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].toLowerCase();
            if (i == 0) {
                result.append(part);
            } else {
                result.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    result.append(part.substring(1));
                }
            }
        }
        return result.toString();
    }
}
