package com.topview.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Results {
    Result[] value() default {};
    
    @interface Result {
        String column() default "";      // 数据库列名
        String property() default "";    // Java性名
    }
}
