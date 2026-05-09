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
    // SQL 语句（静态注解时直接使用，Provider 时动态生成）
    private String sql;
    // 结果映射注解
    private Results results;
    // 选项注解
    private Options options;

    // Provider 动态 SQL 相关字段
    private Class<?> providerType;
    private String providerMethodName;
    private SqlCommandType providerSqlCommandType;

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
        } else if (method.isAnnotationPresent(SelectProvider.class)) {
            SelectProvider p = method.getAnnotation(SelectProvider.class);
            this.type = SqlCommandType.SELECT;
            this.providerType = p.type();
            this.providerMethodName = p.method();
            this.providerSqlCommandType = SqlCommandType.SELECT;
        } else if (method.isAnnotationPresent(InsertProvider.class)) {
            InsertProvider p = method.getAnnotation(InsertProvider.class);
            this.type = SqlCommandType.INSERT;
            this.providerType = p.type();
            this.providerMethodName = p.method();
            this.providerSqlCommandType = SqlCommandType.INSERT;
        } else if (method.isAnnotationPresent(UpdateProvider.class)) {
            UpdateProvider p = method.getAnnotation(UpdateProvider.class);
            this.type = SqlCommandType.UPDATE;
            this.providerType = p.type();
            this.providerMethodName = p.method();
            this.providerSqlCommandType = SqlCommandType.UPDATE;
        } else if (method.isAnnotationPresent(DeleteProvider.class)) {
            DeleteProvider p = method.getAnnotation(DeleteProvider.class);
            this.type = SqlCommandType.DELETE;
            this.providerType = p.type();
            this.providerMethodName = p.method();
            this.providerSqlCommandType = SqlCommandType.DELETE;
        } else {
            this.type = SqlCommandType.UNKNOWN;
            this.sql = null;
        }

        // 获取其他注解
        this.results = method.getAnnotation(Results.class);
        this.options = method.getAnnotation(Options.class);
    }

    /**
     * 判断是否是 Provider 动态方法
     */
    public boolean isProviderMethod() {
        return providerType != null;
    }

    /**
     * 根据实际参数调用 Provider 方法，生成动态 SQL 和参数
     */
    public ProviderSQL resolveProviderSQL(Object[] args) {
        if (providerType == null || providerMethodName == null) {
            return null;
        }
        try {
            Object provider = providerType.getDeclaredConstructor().newInstance();
            Method providerMethod = findProviderMethod(args);
            if (providerMethod == null) {
                throw new RuntimeException("在 Provider 类中找不到方法: " + providerType.getName() + "." + providerMethodName);
            }
            return (ProviderSQL) providerMethod.invoke(provider, args);
        } catch (Exception e) {
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException("调用 Provider 方法失败", e);
        }
    }

    private Method findProviderMethod(Object[] args) {
        // 首先尝试精确匹配参数类型
        for (Method m : providerType.getDeclaredMethods()) {
            if (m.getName().equals(providerMethodName)) {
                Class<?>[] paramTypes = m.getParameterTypes();
                if (paramTypes.length == (args != null ? args.length : 0)) {
                    boolean match = true;
                    if (args != null) {
                        for (int i = 0; i < args.length; i++) {
                            if (args[i] != null) {
                                Class<?> argType = args[i].getClass();
                                Class<?> paramType = paramTypes[i];
                                // 处理基本类型和包装类型的兼容性问题
                                if (!isTypeCompatible(paramType, argType)) {
                                    match = false;
                                    break;
                                }
                            }
                        }
                    }
                    if (match) {
                        return m;
                    }
                }
            }
        }
        
        // 没找到就尝试父类
        Class<?> superClass = providerType.getSuperclass();
        while (superClass != null && superClass != Object.class) {
            for (Method m : superClass.getDeclaredMethods()) {
                if (m.getName().equals(providerMethodName)) {
                    Class<?>[] paramTypes = m.getParameterTypes();
                    if (paramTypes.length == (args != null ? args.length : 0)) {
                        boolean match = true;
                        if (args != null) {
                            for (int i = 0; i < args.length; i++) {
                                if (args[i] != null) {
                                    Class<?> argType = args[i].getClass();
                                    Class<?> paramType = paramTypes[i];
                                    // 处理基本类型和包装类型的兼容性问题
                                    if (!isTypeCompatible(paramType, argType)) {
                                        match = false;
                                        break;
                                    }
                                }
                            }
                        }
                        if (match) {
                            return m;
                        }
                    }
                }
            }
            superClass = superClass.getSuperclass();
        }
        return null;
    }

    /**
     * 检查参数类型是否兼容（包括基本类型和包装类型）
     */
    private boolean isTypeCompatible(Class<?> paramType, Class<?> argType) {
        // 直接 assignable
        if (paramType.isAssignableFrom(argType)) {
            return true;
        }
        
        // 处理基本类型和包装类型的对应关系
        if (paramType.isPrimitive()) {
            return isPrimitiveWrapperMatch(paramType, argType);
        }
        if (argType.isPrimitive()) {
            return isPrimitiveWrapperMatch(argType, paramType);
        }
        
        return false;
    }

    /**
     * 检查基本类型和包装类型是否匹配
     */
    private boolean isPrimitiveWrapperMatch(Class<?> primitiveType, Class<?> wrapperType) {
        if (primitiveType == int.class && wrapperType == Integer.class) return true;
        if (primitiveType == long.class && wrapperType == Long.class) return true;
        if (primitiveType == double.class && wrapperType == Double.class) return true;
        if (primitiveType == float.class && wrapperType == Float.class) return true;
        if (primitiveType == boolean.class && wrapperType == Boolean.class) return true;
        if (primitiveType == char.class && wrapperType == Character.class) return true;
        if (primitiveType == byte.class && wrapperType == Byte.class) return true;
        if (primitiveType == short.class && wrapperType == Short.class) return true;
        return false;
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
