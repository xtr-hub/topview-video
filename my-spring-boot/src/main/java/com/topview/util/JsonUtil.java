package com.topview.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class JsonUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);

    static {
        //忽略未知属性（PS:我之前没配置的时候是怎么跑起来的）
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        //注册Java8时间模块，支持LocalDateTime等类型
        mapper.registerModule(new JavaTimeModule());
        //驼峰转下划线
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    }

    public static ObjectMapper getObjectMapper(){
        return mapper;
    }

    /**
     * 拷贝对象属性到另一个对象的同名属性
     * @param resource
     * @param target
     */
    public static void copyToTargetObject(Object resource, Object target){
        if (resource == null || target == null) {
            return;
        }
        try {
            String json = mapper.writeValueAsString(resource);
            mapper.readerForUpdating(target).readValue(json);
        } catch (JsonProcessingException e) {
            logger.warn("对象拷贝失败: {}", e.getMessage());
        }
    }

    public static <T> T convert(String json, Class<T> targetType) throws JsonProcessingException {
        return mapper.readValue(json, targetType);
    }

    /**
     * 将 String 转换为指定类型
     */
    public static <T> T convert(String json, TypeReference<T> typeRef) throws JsonProcessingException {
        return mapper.readValue(json, typeRef);
    }

    /**
     * 将任意 Java 对象转换为 JSON 字符串
     *
     * @param obj 要序列化的对象（可以是 POJO、Map、List、null 等）
     * @return JSON 字符串
     * @throws IllegalArgumentException 如果序列化失败（包装了原始异常）
     */
    public static String toJson(Object obj) {
        if(obj == null){
            return null;
        }
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("无法将对象转换为 JSON 字符串", e);
        }
    }
}