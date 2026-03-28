package com.topview.binding;

import com.topview.annotation.*;

import java.lang.reflect.Method;

/**
 * 封装 Mapper 方法的所有信息
 */
@MyData
public class MapperMethod {

    /**
     * SQL 命令类型
     */
    public enum SqlCommandType {
        INSERT, UPDATE, DELETE, SELECT, UNKNOWN
    }

    // SQL 命令类型
    private final SqlCommandType type;
    // 方法对象
    private final Method method;
    // 方法名
    private final String name;
    // 参数类型
    private final Class<?>[] parameterTypes;
    // 返回值类型
    private final Class<?> returnType;
    // SQL 语句
    private final String sql;
    // 结果映射注解
    private final Results results;
    // 选项注解
    private final Options options;

    public MapperMethod(Method method) {
        this.method = method;
        this.name = method.getName();
        this.parameterTypes = method.getParameterTypes();
        this.returnType = method.getReturnType();

        // 确定 SQL 类型并获取 SQL 语句
        if (method.isAnnotationPresent(Select.class)) {
            this.type = SqlCommandType.SELECT;
            this.sql = method.getAnnotation(Select.class).value();
        } else if (method.isAnnotationPresent(Insert.class)) {
            this.type = SqlCommandType.INSERT;
            this.sql = method.getAnnotation(Insert.class).value();
        } else if (method.isAnnotationPresent(Update.class)) {
            this.type = SqlCommandType.UPDATE;
            this.sql = method.getAnnotation(Update.class).value();
        } else if (method.isAnnotationPresent(Delete.class)) {
            this.type = SqlCommandType.DELETE;
            this.sql = method.getAnnotation(Delete.class).value();
        } else {
            this.type = SqlCommandType.UNKNOWN;
            this.sql = null;
        }

        // 获取其他注解
        this.results = method.getAnnotation(Results.class);
        this.options = method.getAnnotation(Options.class);
    }
}