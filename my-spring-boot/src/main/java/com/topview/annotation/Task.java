package com.topview.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Task {

    String value() default "";

    //单位毫秒
    long interval() default 0;

}
