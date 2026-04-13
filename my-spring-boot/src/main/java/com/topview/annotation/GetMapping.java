package com.topview.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestMapping(method = RequestMethod.GET)
public @interface GetMapping {
    String[] value() default {};
}
