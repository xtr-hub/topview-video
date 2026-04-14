package com.topview.model;

import java.lang.reflect.Method;
import java.util.Map;

public class AbstractController {

    private Object controller;

    private Map<HttpUrl, Method> controllerMethod;

    private String url;

    public AbstractController() {
    }

    public AbstractController(Object controller, Map<HttpUrl, Method> controllerMethod, String url) {
        this.controller = controller;
        this.controllerMethod = controllerMethod;
        this.url = url;
    }

    /**
     * 获取
     * @return controller
     */
    public Object getController() {
        return controller;
    }

    /**
     * 设置
     * @param controller
     */
    public void setController(Object controller) {
        this.controller = controller;
    }

    /**
     * 获取
     * @return controllerMethod
     */
    public Map<HttpUrl, Method> getControllerMethod() {
        return controllerMethod;
    }

    /**
     * 设置
     * @param controllerMethod
     */
    public void setControllerMethod(Map<HttpUrl, Method> controllerMethod) {
        this.controllerMethod = controllerMethod;
    }

    /**
     * 获取
     * @return url
     */
    public String getUrl() {
        return url;
    }

    /**
     * 设置
     * @param url
     */
    public void setUrl(String url) {
        this.url = url;
    }

    public String toString() {
        return "AbstractController{controller = " + controller + ", controllerMethod = " + controllerMethod + ", url = " + url + "}";
    }
}
