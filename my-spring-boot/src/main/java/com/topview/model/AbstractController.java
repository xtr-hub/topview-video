package com.topview.model;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

/**
 * 所用Controller类的总集
 */
public class AbstractController {

    private Set<Object> controller;

    private Map<HttpUrl, Method> controllerMethod;

    public AbstractController() {
    }

    public AbstractController(Set<Object> controller, Map<HttpUrl, Method> controllerMethod) {
        this.controller = controller;
        this.controllerMethod = controllerMethod;
    }

    public Method getMethod(HttpUrl httpUrl) {
        return controllerMethod.get(httpUrl);
    }

    /**
     * 获取
     *
     * @return controller
     */
    public Set<Object> getController() {
        return controller;
    }

    /**
     * 设置
     *
     * @param controller
     */
    public void setController(Set<Object> controller) {
        this.controller = controller;
    }

    /**
     * 获取
     *
     * @return controllerMethod
     */
    public Map<HttpUrl, Method> getControllerMethod() {
        return controllerMethod;
    }

    /**
     * 设置
     *
     * @param controllerMethod
     */
    public void setControllerMethod(Map<HttpUrl, Method> controllerMethod) {
        this.controllerMethod = controllerMethod;
    }

    public String toString() {
        return "AbstractController{controller = " + controller + ", controllerMethod = " + controllerMethod + "}";
    }
}
