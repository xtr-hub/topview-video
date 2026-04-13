package com.topview.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestMapping(method = RequestMethod.POST)
public @interface PostMapping {
    String[] value() default {};
}
