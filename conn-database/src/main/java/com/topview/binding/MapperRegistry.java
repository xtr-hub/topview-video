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
        // 判断是否为接口
        if (!type.isInterface()) {
            throw new RuntimeException("Type " + type + " is not an interface");
        }
        // 判断是否有@Mapper 注解
        if (!type.isAnnotationPresent(Mapper.class)) {
            throw new RuntimeException("Type " + type + " is not annotated with @Mapper");
        }
        if (knownMappers.contains(type)) {
            return;
        }
        knownMappers.add(type);
        // 如果缓存中不存在该 Mapper，则创建 MapperProxy，防止创建多个 MapperProxy
        if (mapperProxyCache.containsKey(type))
            return;
        mapperProxyCache.put(type, new MapperProxy<>(type, new DefaultSqlSession()));

    }

    public <T> T getMapper(Class<T> type, SqlSession sqlSession) {
        // 检查是否注册
        if (!knownMappers.contains(type))
            throw new RuntimeException(type + "未注册");
        // 从缓存获取
        if (mapperProxyCache.containsKey(type)) {
            return (T) mapperProxyCache.get(type);
        }
        // 缓存没有就创建代理
        T mapper = (T) Proxy.newProxyInstance(type.getClassLoader(),
                new Class[] { type },
                new MapperProxy<>(type, sqlSession));
        // 添加进缓存
        mapperProxyCache.put(type, mapper);
        return mapper;
    }

    // 检查接口是否注册
    public <T> boolean hasMapper(Class<T> type) {
        return knownMappers.contains(type);
    }
}
