package com.topview;

import com.topview.result.Result;

/**
 * 测试 Result 类是否能被 MyDataProcessor 识别并生成 getter/setter
 */
public class ResultTest {

    public static void main(String[] args) {
        System.out.println("=== 测试 Result 类的 getter/setter 是否生成 ===");
        
        // 创建 Result 对象
        Result<String> result = new Result<>();
        
        // 测试 setter
        System.out.println("1. 测试 setter...");
        result.setCode(1);
        result.setMsg("success");
        result.setData("测试数据");
        System.out.println("   setter 调用成功！");
        
        // 测试 getter
        System.out.println("2. 测试 getter...");
        Integer code = result.getCode();
        String msg = result.getMsg();
        String data = result.getData();
        
        System.out.println("   code: " + code);
        System.out.println("   msg: " + msg);
        System.out.println("   data: " + data);
        
        // 测试静态方法
        System.out.println("3. 测试静态方法...");
        Result<String> successResult = Result.success("成功数据");
        System.out.println("   successResult.code: " + successResult.getCode());
        System.out.println("   successResult.data: " + successResult.getData());
        
        Result<String> errorResult = Result.error("错误信息");
        System.out.println("   errorResult.code: " + errorResult.getCode());
        System.out.println("   errorResult.msg: " + errorResult.getMsg());
        
        System.out.println("\n=== 测试通过！MyDataProcessor 正常工作 ===");
    }
}
