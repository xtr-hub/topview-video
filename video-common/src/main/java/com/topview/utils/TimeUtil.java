package com.topview.utils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class TimeUtil {
    private static final long BEGAN_TIMESTAMP = 1767225600L;
    public static final DateTimeFormatter PATTERN = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static long getCurrTimeStamp(){
        //获取当前时间戳
        return LocalDateTime.now().toEpochSecond(ZoneOffset.UTC) - BEGAN_TIMESTAMP;
    }

    public static String nowFormat(String pattern){
       return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
    }

    public static String nowFormat(){
        return LocalDateTime.now().format(PATTERN);
    }

    public static String format(LocalDateTime localDateTime){
        return localDateTime.format(PATTERN);
    }

    public static String format(LocalDateTime localDateTime, String pattern){
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }
}
