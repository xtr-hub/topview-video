package com.topview.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Component
@Controller
public @interface RequestController {

    String[] value() default {};
}
