package com.topview.binding;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.topview.annotation.Mapper;
import com.topview.core.MapperProxy;
import com.topview.session.DefaultSqlSession;
import com.topview.session.SqlSession;

public class MapperRegistry {
    // 记录所有已经注册的 Mapper
    private final Set<Class<?>> knownMappers = new HashSet<>();
    // Mapper 接口对应的 MapperProxy
    private final Map<Class<?>, Object> mapperProxyCache = new HashMap<>();

    // 添加 Mapper 到注册 set
    public void addMapper(Class<?> type) {
        if (!type.isInterface()) {
            throw new RuntimeException("Type " + type + " is not an interface");
        }
        if (!type.isAnnotationPresent(Mapper.class)) {
            throw new RuntimeException("Type " + type + " is not annotated with @Mapper");
        }
        knownMappers.add(type);
    }

    public <T> T getMapper(Class<T> type, SqlSession sqlSession) {
        if (!knownMappers.contains(type)) {
            addMapper(type);
        }
        if (mapperProxyCache.containsKey(type)) {
            return (T) mapperProxyCache.get(type);
        }
        T mapper = (T) Proxy.newProxyInstance(type.getClassLoader(),
                new Class[] { type },
                new MapperProxy<>(type, sqlSession));
        mapperProxyCache.put(type, mapper);
        return mapper;
    }

    // 检查接口是否注册
    public <T> boolean hasMapper(Class<T> type) {
        return knownMappers.contains(type);
    }
}
