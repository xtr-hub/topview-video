package com.topview.controller;

import com.topview.annotation.PostMapping;
import com.topview.annotation.RequestController;

@RequestController("/hello")
public class TestController {

    @PostMapping("/world")
    public void test() {
        System.out.println("hello world");
    }

}
