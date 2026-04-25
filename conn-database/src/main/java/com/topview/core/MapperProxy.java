package com.topview.core;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.topview.annotation.Column;
import com.topview.annotation.Entity;
import com.topview.annotation.Param;
import com.topview.annotation.ProviderSQL;
import com.topview.binding.MapperMethod;
import com.topview.session.SqlSession;

// 一个 mapper 接口对应一个代理类，对应一个链接
public class MapperProxy<T> implements InvocationHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(MapperProxy.class);
    
    // mapper 接口
    private final Class<T> mapperInterface;
    // sql 具体操作类
    private final SqlSession sqlSession;

    public MapperProxy(Class<T> mapperInterface, SqlSession sqlSession) {
        this.mapperInterface = mapperInterface;
        this.sqlSession = sqlSession;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 拦截器方法
        String methodName = method.getName();
        if (methodName.equals("toString") || methodName.equals("hashCode") || methodName.equals("equals")) {
            return method.invoke(this, args);
        }
        
        logger.debug("调用Mapper方法: {}.{}", mapperInterface.getSimpleName(), methodName);
        
        // 转换 method 为 MapperMethod
        MapperMethod mapperMethod = new MapperMethod(method);
        MapperMethod.SqlCommandType type = mapperMethod.getSqlCommandType();
        logger.debug("SQL命令类型: {}", type);

        // 如果是 Provider 动态方法，先调用 Provider 获取 SQL 和参数
        if (mapperMethod.isProviderMethod()) {
            ProviderSQL providerSQL = mapperMethod.resolveProviderSQL(args);
            if (providerSQL == null) {
                throw new RuntimeException("Provider 方法返回 null");
            }
            // 用动态生成的 SQL 替换 MapperMethod 中的 sql（通过反射替换私有字段）
            try {
                java.lang.reflect.Field sqlField = MapperMethod.class.getDeclaredField("sql");
                sqlField.setAccessible(true);
                sqlField.set(mapperMethod, providerSQL.getSql());
            } catch (Exception e) {
                throw new RuntimeException("替换动态 SQL 失败", e);
            }
            args = providerSQL.getParams();
        }

        // 如果参数只有一个并且没有给注解，那就认为是封装的对象,进行解封装
        if(args != null && args.length == 1){
            Object param = args[0];
            if(param != null && !param.getClass().isAnnotationPresent(Param.class)){
                if(param.getClass().isAnnotationPresent(Entity.class)){
                    logger.debug("检测到@Entity注解，按@Column提取字段");
                    args = extractFieldsByColumnAnnotation(param, mapperMethod.getSql());
                } else {
                    logger.debug("按所有字段提取参数");
                    args = getAllFields(param);
                }
            }
        }

        // 根据 SQL 类型执行不同的操作
        Object result;
        switch (type) {
            case SELECT:
                // 根据返回类型决定调用 selectOne 还是 selectList
                if (method.getReturnType() == List.class) {
                    logger.debug("执行查询列表");
                    result = sqlSession.selectList(mapperMethod, args);
                } else {
                    logger.debug("执行查询单对象");
                    result = sqlSession.selectOne(mapperMethod, args);
                }
                break;
            case INSERT:
            case UPDATE:
            case DELETE:
                logger.debug("执行更新操作");
                result = sqlSession.update(mapperMethod, args);
                break;
            default:
                logger.error("未知的 SQL 命令类型：{}", type);
                throw new RuntimeException("未知的 SQL 命令类型：" + type);
        }
        
        logger.debug("Mapper方法执行完成");
        return result;
    }
    
    private static Object[] extractFieldsByColumnAnnotation(Object obj, String sql) {
        List<String> columnNames = extractColumnNames(sql);
        if (columnNames.isEmpty()) {
            return getAllFields(obj);
        }
        
        Map<String, Field> columnFieldMap = getColumnFieldMap(obj);
        List<Object> values = new ArrayList<>();
        
        for (String columnName : columnNames) {
            Field field = columnFieldMap.get(columnName);
            if (field != null) {
                try {
                    field.setAccessible(true);
                    values.add(field.get(obj));
                } catch (IllegalAccessException e) {
                    values.add(null);
                }
            } else {
                values.add(null);
            }
        }
        
        return values.toArray();
    }
    
    private static Map<String, Field> getColumnFieldMap(Object obj) {
        Map<String, Field> columnFieldMap = new LinkedHashMap<>();
        Class<?> currentClass = obj.getClass();
        
        while (currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                if (field.isAnnotationPresent(Column.class)) {
                    String columnName = field.getAnnotation(Column.class).value();
                    if (!columnName.isEmpty()) {
                        columnFieldMap.put(columnName, field);
                    } else {
                        columnFieldMap.put(field.getName(), field);
                    }
                }
            }
            currentClass = currentClass.getSuperclass();
        }
        
        return columnFieldMap;
    }
    
    private static List<String> extractColumnNames(String sql) {
        List<String> columns = new ArrayList<>();
        Pattern pattern = Pattern.compile("insert\\s+into\\s+\\w+\\s*\\(([^)]+)\\)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(sql);
        
        if (matcher.find()) {
            String columnPart = matcher.group(1);
            String[] parts = columnPart.split(",");
            for (String part : parts) {
                columns.add(part.trim());
            }
        }
        
        return columns;
    }
    
    private static Object[] getAllFields(Object obj){
        Class<?> clazz = obj.getClass();
        if(clazz.isPrimitive() || clazz == String.class || Number.class.isAssignableFrom(clazz)) {
            return new Object[]{obj};
        }
        if(clazz.isArray()){
            return (Object[]) obj;
        }
        if(List.class.isAssignableFrom(clazz)){
            List<?> list = (List<?>) obj;
            return list.toArray();
        }
        List<Object> list = new ArrayList<>();
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            for (Field field : currentClass.getDeclaredFields()) {
                field.setAccessible(true);
                try {
                    list.add(field.get(obj));
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
            currentClass = currentClass.getSuperclass();
        }
        return list.toArray();
    }

}
