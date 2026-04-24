package com.topview;

import com.topview.core.impl.SpringApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//TIP 要<b>运行</b>代码，请按 <shortcut actionId="Run"/> 或
// 点击装订区域中的 <icon src="AllIcons.Actions.Execute"/> 图标。
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Video Management System 启动");
        try {
            SpringApplication.run(Main.class, args);
            logger.info("应用启动流程完成");
        } catch (Exception e) {
            logger.error("应用启动失败: {}", e.getMessage(), e);
        }
    }
}