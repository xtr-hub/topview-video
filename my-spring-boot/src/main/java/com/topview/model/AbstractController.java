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

    public AbstractController() {
        this.controller = new HashMap<>();
        this.controllerMethod = new HashMap<>();
        this.methodToControllerName = new HashMap<>();
    }

    public AbstractController(Map<String, Object> controller, Map<HttpUrl, Method> controllerMethod) {
        this.controller = controller;
        this.controllerMethod = controllerMethod;
        this.methodToControllerName = new HashMap<>();
    }

    public Method getMethod(HttpUrl httpUrl) {
        return controllerMethod.get(httpUrl);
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
    }

    public String getControllerName(HttpUrl url) {
        return methodToControllerName.get(url);
    }

    public String toString() {
        return "AbstractController{controller = " + controller + ", controllerMethod = " + controllerMethod + "}";
    }
}
