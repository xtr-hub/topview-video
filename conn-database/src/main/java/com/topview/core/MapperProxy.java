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

import com.topview.annotation.Param;
import com.topview.binding.MapperMethod;
import com.topview.session.SqlSession;

// 一个 mapper 接口对应一个代理类，对应一个链接
public class MapperProxy<T> implements InvocationHandler {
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
        // 转换 method 为 MapperMethod
        MapperMethod mapperMethod = new MapperMethod(method);
        MapperMethod.SqlCommandType type = mapperMethod.getSqlCommandType();

        // 如果参数只有一个并且没有给注解，那就认为是封装的对象,进行解封装
        if(args != null && args.length == 1){
            Object param = args[0];
            if(param != null && !param.getClass().isAnnotationPresent(Param.class)){
                args = getAllFields(param);
            }
        }

        // 根据 SQL 类型执行不同的操作
        switch (type) {
            case SELECT:
                // 根据返回类型决定调用 selectOne 还是 selectList
                if (method.getReturnType() == List.class) {
                    return sqlSession.selectList(mapperMethod, args);
                } else {
                    return sqlSession.selectOne(mapperMethod, args);
                }
            case INSERT:
            case UPDATE:
            case DELETE:
                return sqlSession.update(mapperMethod, args);
            default:
                throw new RuntimeException("未知的 SQL 命令类型：" + type);
        }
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
