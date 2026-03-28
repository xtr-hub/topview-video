package com.topview.annotation;

import java.lang.annotation.*;

/**
 * 标识 Mapper 接口
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Mapper {
}
