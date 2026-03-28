package com.topview.core;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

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
        if(args.length == 1 && args.getClass().getAnnotation(Param.class) == null){
            args = getAllFields(args[0]);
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
    
    //解封装,顺便进行一些类型转换
    private static Object[] getAllFields(Object obj){
        //排除基本类型及其应用类型
        Class<?> clazz = obj.getClass();
        if(clazz.isPrimitive() || clazz.isAssignableFrom(String.class) || clazz.isAssignableFrom(Number.class)) {
            return new Object[]{obj};
        }
        if(clazz.isArray()){
            //如果是数组就返回数组第一个元素
            return new Object[]{((Object[]) obj)[0]};
        }
        if(clazz.isAssignableFrom(List.class)){
            //如果是List就返回List第一个元素
            return new Object[]{((List<?>) obj).get(0)};
        }
        List<Object> list = new ArrayList<>();
        for (Field field : obj.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                list.add(field.get(obj));
            } catch (IllegalArgumentException | IllegalAccessException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        return list.toArray();
    }

}
