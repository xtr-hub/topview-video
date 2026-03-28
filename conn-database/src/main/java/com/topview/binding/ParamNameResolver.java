package com.topview.binding;

import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;

import com.topview.annotation.Param;

/**
 * 参数名解析器，将方法参数解析为参数名值对
 */
public class ParamNameResolver {

    
     //获取参数名值对
    public static Map<String, Object> getParamNameValuePairs(Parameter[] parameters, Object[] args) {
        Map<String, Object> paramNameValuePairs = new HashMap<>();

        if (parameters == null || parameters.length == 0) {
            return paramNameValuePairs;
        }

        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            Object argValue = (args != null && i < args.length) ? args[i] : null;

            // 检查是否有@Param 注解
            if (parameter.isAnnotationPresent(Param.class)) {
                Param paramAnnotation = parameter.getAnnotation(Param.class);
                paramNameValuePairs.put(paramAnnotation.value(), argValue);
            } else {
                // 没有@Param 注解，使用参数名作为 key
                paramNameValuePairs.put(parameter.getName(), argValue);
            }
        }

        return paramNameValuePairs;
    }
}
