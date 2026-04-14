package com.topview.controller;

import com.topview.annotation.GetMapping;
import com.topview.annotation.RequestController;

@RequestController("/hello")
public class TestController {

    @GetMapping("/world")
    public void test(int i) {
        System.out.println("hello world" + i);
    }

}
