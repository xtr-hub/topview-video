package com.topview.core;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.topview.annotation.Results;
import com.topview.binding.MapperMethod;
import com.topview.binding.MapperMethod.SqlCommandType;

/**
 * SQL 执行器，负责执行 SQL 语句并将结果映射到 Java 对象
 */
public class SqlExecutor {
    
    private static final Logger logger = LoggerFactory.getLogger(SqlExecutor.class);

    /**
     * 执行查询，返回单个对象
     */
    public <T> T queryForObject(Connection connection, MapperMethod mapperMethod, Object[] params, Class<T> resultType)
            throws SQLException {
        String sql = mapperMethod.getSql();
        logger.info("SQL查询[单对象]: {} 参数: {}", sql, formatParams(params));
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParameters(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    T result = mapResultSet(resultSet, resultType, mapperMethod.getResults());
                    logger.info("SQL查询完成: 返回1条");
                    return result;
                }
            }
        }
        logger.info("SQL查询完成: 无结果");
        return null;
    }

    /**
     * 执行查询，返回对象列表
     */
    public <T> List<T> queryForList(Connection connection, MapperMethod mapperMethod, Object[] params,
            Class<T> resultType)
            throws SQLException {
        String sql = mapperMethod.getSql();
        logger.info("SQL查询[列表]: {} 参数: {}", sql, formatParams(params));
        List<T> list = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            setParameters(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    list.add(mapResultSet(resultSet, resultType, mapperMethod.getResults()));
                }
            }
        }
        logger.info("SQL查询完成: {}条", list.size());
        return list;
    }

    /**
     * 执行更新操作（INSERT/UPDATE/DELETE）
     */
    public int update(Connection connection, MapperMethod mapperMethod, Object[] params) throws SQLException {
        String sql = mapperMethod.getSql();
        logger.info("SQL更新[{}]: {} 参数: {}", mapperMethod.getSqlCommandType(), sql, formatParams(params));
        try (PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setParameters(statement, params);
            if (mapperMethod.getSqlCommandType() == SqlCommandType.INSERT && mapperMethod.getOptions() != null) {
                try (ResultSet resultSet = statement.getGeneratedKeys()) {
                    if (resultSet.next()) {
                        Object key = resultSet.getObject(1);
                        Field field = params[0].getClass().getDeclaredField("id");
                        field.setAccessible(true);
                        field.set(params[0], key);
                        logger.info("INSERT完成, 生成主键: {}", key);
                    }
                } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
                    logger.warn("获取生成的主键失败", e);
                }
            }
            int rows = statement.executeUpdate();
            logger.info("SQL更新完成: 影响{}行", rows);
            return rows;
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
        // 处理包装类型：Long/Integer等没有无参构造函数，直接从ResultSet读取
        if (clazz == Long.class || clazz == long.class) {
            Object val = resultSet.getObject(1);
            if (val instanceof BigInteger) {
                return clazz.cast(((BigInteger) val).longValue());
            }
            return clazz.cast(val);
        }
        if (clazz == Integer.class || clazz == int.class) {
            Object val = resultSet.getObject(1);
            if (val instanceof BigInteger) {
                return clazz.cast(((BigInteger) val).intValue());
            }
            return clazz.cast(val);
        }
        if (clazz == Double.class || clazz == double.class) {
            Object val = resultSet.getObject(1);
            if (val instanceof BigDecimal) {
                return clazz.cast(((BigDecimal) val).doubleValue());
            }
            return clazz.cast(val);
        }
        if (clazz == String.class) {
            return clazz.cast(resultSet.getString(1));
        }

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
                
                logger.debug("处理字段: {} (列名: {}), 值类型: {}, 目标类型: {}", 
                    propertyName, columnName, 
                    value != null ? value.getClass().getSimpleName() : "null",
                    field.getType().getSimpleName());
                
                // 类型转换：处理数值类型不匹配的问题
                value = convertValue(value, field.getType());
                
                field.set(object, value);
                logger.debug("字段 {} 设置完成，最终值: {}", propertyName, value);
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
     * 格式化参数用于日志输出
     */
    private String formatParams(Object[] params) {
        if (params == null || params.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < params.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(params[i] != null ? params[i].toString() : "null");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * 转换值类型以匹配字段类型
     */
    private Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }
        
        // 如果已经是目标类型，直接返回
        if (targetType.isInstance(value)) {
            return value;
        }
        
        logger.debug("类型转换: {} -> {}", value.getClass().getSimpleName(), targetType.getSimpleName());
        
        // 处理 Timestamp -> LocalDateTime
        if (value instanceof Timestamp && targetType == LocalDateTime.class) {
            LocalDateTime result = ((Timestamp) value).toLocalDateTime();
            logger.debug("Timestamp 转换为 LocalDateTime: {}", result);
            return result;
        }
        
        // 处理 Date -> LocalDate
        if (value instanceof Date && targetType == LocalDate.class) {
            return ((Date) value).toLocalDate();
        }
        
        // 处理 Time -> LocalTime
        if (value instanceof Time && targetType == LocalTime.class) {
            return ((Time) value).toLocalTime();
        }
        
        // 处理 BigInteger 类型转换
        if (value instanceof BigInteger) {
            BigInteger bigInt = (BigInteger) value;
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
        
        // 处理 BigDecimal 类型转换
        if (value instanceof BigDecimal) {
            BigDecimal bigDec = (BigDecimal) value;
            if (targetType == Double.class || targetType == double.class) {
                return bigDec.doubleValue();
            } else if (targetType == Float.class || targetType == float.class) {
                return bigDec.floatValue();
            }
        }
        
        // 处理 Number 类型的通用转换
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
        
        logger.debug("无法转换或不需转换，返回原值");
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
