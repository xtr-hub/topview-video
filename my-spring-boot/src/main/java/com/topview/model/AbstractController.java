package com.topview.model;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 所用Controller类的总集
 */
public class AbstractController {

    private Map<String, Object> controller;//存实例化之后的Controller

    private Map<HttpUrl, Method> controllerMethod;//存Method

    private Map<HttpUrl, String> methodToControllerName;//映射表存Method与Controller的关系

    private Map<HttpUrl, String> urlPatternMap;//存储URL模式，用于路径参数匹配

    public AbstractController() {
        this.controller = new HashMap<>();
        this.controllerMethod = new HashMap<>();
        this.methodToControllerName = new HashMap<>();
        this.urlPatternMap = new HashMap<>();
    }

    public AbstractController(Map<String, Object> controller, Map<HttpUrl, Method> controllerMethod) {
        this.controller = controller;
        this.controllerMethod = controllerMethod;
        this.methodToControllerName = new HashMap<>();
        this.urlPatternMap = new HashMap<>();
    }

    public Method getMethod(HttpUrl httpUrl) {
        Method exactMatch = controllerMethod.get(httpUrl);
        if (exactMatch != null) {
            return exactMatch;
        }
        
        for (Map.Entry<HttpUrl, String> entry : urlPatternMap.entrySet()) {
            String pattern = entry.getValue();
            HttpUrl patternUrl = entry.getKey();
            
            if (patternUrl.getType() != httpUrl.getType()) {
                continue;
            }
            
            if (matchPathPattern(pattern, httpUrl.getUrl())) {
                return controllerMethod.get(patternUrl);
            }
        }
        
        return null;
    }

    public void putController(String name, Object controller) {
        this.controller.put(name, controller);
    }

    public Object getController(String name) {
        return controller.get(name);
    }

    public Map<String, Object> getControllers() {
        return controller;
    }

    public Map<HttpUrl, Method> getControllerMethod() {
        return controllerMethod;
    }

    public void putMethod(HttpUrl url, Method method, String controllerName) {
        this.controllerMethod.put(url, method);
        this.methodToControllerName.put(url, controllerName);
        this.urlPatternMap.put(url, url.getUrl());
    }

    private boolean matchPathPattern(String pattern, String path) {
        if (pattern == null || path == null) {
            return false;
        }
        
        if (!pattern.contains("{")) {
            return pattern.equals(path);
        }
        
        String[] patternParts = pattern.split("/");
        String[] pathParts = path.split("/");
        
        if (patternParts.length != pathParts.length) {
            return false;
        }
        
        for (int i = 0; i < patternParts.length; i++) {
            if (patternParts[i].startsWith("{") && patternParts[i].endsWith("}")) {
                continue;
            }
            if (!patternParts[i].equals(pathParts[i])) {
                return false;
            }
        }
        
        return true;
    }

    public String getUrlPattern(HttpUrl url) {
        return urlPatternMap.get(url);
    }

    public String getControllerName(HttpUrl url) {
        return methodToControllerName.get(url);
    }

    public String toString() {
        return "AbstractController{controller = " + controller + ", controllerMethod = " + controllerMethod + "}";
    }
}
