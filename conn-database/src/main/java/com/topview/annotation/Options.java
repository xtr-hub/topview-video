package com.topview.annotation;

import java.lang.annotation.*;

/**
 * SQL 执行选项配置
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Options {
    /**
     * 是否使用数据库生成的主键（自增）
     */
    boolean useGeneratedKeys() default false;

    /**
     * 主键值回写到 Java 对象的属性名
     */
    String keyProperty() default "";
}
