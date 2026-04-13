package com.topview.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RestMapping {

    String[] value() default {};

    RequestMethod[] method() default {};

}
