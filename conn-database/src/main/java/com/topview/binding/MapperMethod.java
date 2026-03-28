package com.topview.binding;

import com.topview.annotation.*;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 封装 Mapper 方法的所有信息
 */
public class MapperMethod {

    /**
     * SQL 命令类型
     */
    public enum SqlCommandType {
        INSERT, UPDATE, DELETE, SELECT, UNKNOWN
    }

    // SQL 命令类型
    private SqlCommandType type;
    // 方法对象
    private Method method;
    // 方法名
    private String name;
    // 参数类型
    private final Class<?>[] parameterTypes;
    // 返回值类型
    private final Class<?> returnType;
    // SQL 语句
    private String sql;
    // 结果映射注解
    private Results results;
    // 选项注解
    private Options options;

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

    /**
     * 解析参数名值对
     */
    public Map<String, Object> getParamNameValuePairs(Object[] args) {
        return ParamNameResolver.getParamNameValuePairs(this.method.getParameters(), args);
    }

    public Class<?> getReturnType() {
        return this.returnType;
    }

    public SqlCommandType getSqlCommandType() {
        return this.type;
    }

    public String getSql() {
        return this.sql;
    }

    public Results getResults() {
        return this.results;
    }

    public Options getOptions() {
        return this.options;
    }

    public Method getMethod() {
        return this.method;
    }

    public String getName() {
        return this.name;
    }

    public Class<?>[] getParameterTypes() {
        return this.parameterTypes;
    }
}
