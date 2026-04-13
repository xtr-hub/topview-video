package com.topview.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestMapping(method = RequestMethod.PUT)
public @interface PutMapping {
    String[] value() default {};
}
