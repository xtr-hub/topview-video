package com.topview.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.Documented;

/**
 * 动态 SQL 提供者返回对象
 * SQL 使用 ? 占位符，参数数组必须与 ? 顺序一一对应
 */
public class ProviderSQL {
    private final String sql;
    private final Object[] params;

    public ProviderSQL(String sql, Object... params) {
        this.sql = sql;
        this.params = params;
    }

    public String getSql() {
        return sql;
    }

    public Object[] getParams() {
        return params;
    }
}
