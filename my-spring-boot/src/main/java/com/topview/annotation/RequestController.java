package com.topview.annotation;

@Controller
public @interface RequestController {

    String[] value() default {};
}
