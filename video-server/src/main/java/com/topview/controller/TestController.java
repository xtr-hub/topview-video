package com.topview.controller;

import com.topview.annotation.GetMapping;
import com.topview.annotation.RequestParam;
import com.topview.annotation.RequestController;

@RequestController("/hello")
public class TestController {

    @GetMapping("/world")
    public void test(@RequestParam("i") int i) {
        System.out.println("hello world" + i);
    }

}
