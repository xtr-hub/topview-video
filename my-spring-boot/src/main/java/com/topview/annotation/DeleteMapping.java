package com.topview.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestMapping(method = RequestMethod.DELETE)
public @interface DeleteMapping {
    String[] value() default {};
}
