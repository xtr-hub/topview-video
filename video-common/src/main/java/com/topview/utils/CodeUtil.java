package com.topview.utils;

import java.util.Random;

public class CodeUtil {
    public static String getCode() {
        Random random = new Random();
        String code = "";
        char r1 = (char) (random.nextInt(26) + 65);
        char r2 = (char) (random.nextInt(26) + 97);
        char[] c = new char[5];
        for (int i = 0; i < 5; i++) {
            c[i] = (char) (random.nextInt(10) + '0');
        }
        int temp1 = random.nextInt(5);
        int temp2 = random.nextInt(5);
        c[temp1] = r1;
        c[temp2] = r2;
        for (int i = 0; i < 5; i++) {
            code += c[i];
        }
        return code;
    }

    // ------------------------------------
    // 数字转中文（个位）
    // 可恶啊，shi被发现了
    // ------------------------------------
    public static String singleDigitConversion(int num) {
        if (num > 10 || num < 0) {
            System.out.println("请输入 0 到 10 之间的数");
            return "";
        }
        String[] digits = {"", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};
        return digits[num];
    }

    // ------------------------------------
    // 数字转中文（0~100000）
    // ------------------------------------
    public static String digitalTransformation(int num) {
        if (num > 100000 || num < 0) {
            System.out.println("请输入 0 到 100000 之间的数");
            return "";
        }

        if (num <= 10) {
            return num == 0 ? "零" : singleDigitConversion(num);
        } else if (num < 100) {
            if (num < 20) {
                return "十" + singleDigitConversion(num % 10);
            } else {
                return singleDigitConversion(num / 10) + "十" + singleDigitConversion(num % 10);
            }
        } else if (num < 1000) {
            if (num % 100 == 0) {
                return singleDigitConversion(num / 100) + "百";
            } else if ((num / 10) % 10 == 0) {
                return singleDigitConversion(num / 100) + "百零" + digitalTransformation(num % 100);
            } else {
                return singleDigitConversion(num / 100) + "百" + digitalTransformation(num % 100);
            }
        } else if (num < 10000) {
            if (num % 1000 == 0) {
                return singleDigitConversion(num / 1000) + "千";
            } else if ((num / 100) % 10 == 0) {
                return singleDigitConversion(num / 1000) + "千零" + digitalTransformation(num % 100);
            } else {
                return singleDigitConversion(num / 1000) + "千" + digitalTransformation(num % 1000);
            }
        } else {
            if (num % 10000 == 0) {
                return singleDigitConversion(num / 10000) + "万";
            } else {
                return singleDigitConversion(num / 10000) + "万" + digitalTransformation(num % 10000);
            }
        }
    }
}
