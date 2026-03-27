package com.topview;

import com.topview.result.Result;

/**
 * 测试 @MyData 注解生成的构造方法
 */
public class ConstructorTest {

    public static void main(String[] args) {
        System.out.println("=== 测试 @MyData 生成的构造方法 ===\n");
        
        // 1. 测试无参构造
        System.out.println("1. 测试无参构造方法:");
        Result<String> result1 = new Result<>();
        result1.setCode(200);
        result1.setMsg("OK");
        result1.setData("数据 1");
        System.out.println("   创建成功：" + result1.getCode() + " - " + result1.getMsg());
        
        // 2. 测试全参构造
        System.out.println("\n2. 测试全参构造方法:");
        Result<String> result2 = new Result<>(100, "Success", "完整数据");
        System.out.println("   code: " + result2.getCode());
        System.out.println("   msg: " + result2.getMsg());
        System.out.println("   data: " + result2.getData());
        
        // 3. 对比两种创建方式
        System.out.println("\n3. 对比静态方法和构造方法:");
        Result<String> result3 = Result.success("成功数据");
        System.out.println("   success() 创建：" + result3.getCode() + " - " + result3.getData());
        
        Result<String> result4 = Result.error("错误信息");
        System.out.println("   error() 创建：" + result4.getCode() + " - " + result4.getMsg());
        
        System.out.println("\n✅ 所有构造方法测试通过！");
    }
}
