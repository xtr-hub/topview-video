package com.topview;

import com.topview.core.impl.SpringApplication;
import com.topview.util.JsonUtil;

import java.util.logging.Logger;

//TIP 要<b>运行</b>代码，请按 <shortcut actionId="Run"/> 或
// 点击装订区域中的 <icon src="AllIcons.Actions.Execute"/> 图标。
public class Main {
    private static final Logger logger = Logger.getLogger(JsonUtil.class.getName());

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args, null);
    }
}