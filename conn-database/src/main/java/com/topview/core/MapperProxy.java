package com.topview.core;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import com.topview.annotation.Select;
import com.topview.session.SqlSession;

//一个mapper接口对应一个代理类，对应一个链接
public class MapperProxy<T> implements InvocationHandler {
    // mapper接口
    private final Class<T> mapperInterface;
    // sql具体操作类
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
        if (method.isAnnotationPresent(Select.class)) {
            
        }
        // TODO 拦截器方法
        return null;
    }

}
