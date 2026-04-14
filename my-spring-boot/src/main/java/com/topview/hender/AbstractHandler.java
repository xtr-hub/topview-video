package com.topview.hender;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.topview.model.AbstractController;
import com.topview.model.HttpUrl;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * 路由器,负责分发url
 */
public class AbstractHandler implements HttpHandler {

    private AbstractController controller;

    //TODO加入不同的url前缀标识

    public AbstractHandler(AbstractController controller){
        this.controller = controller;
    }

    //核心：路由分发逻辑
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestMethod = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        
        HttpUrl.Type type = convertToHttpUrlType(requestMethod);
        if (type == null) {
            sendResponse(exchange, 405, "Method Not Allowed");
            return;
        }
        
        Map<HttpUrl, Method> controllerMethods = controller.getControllerMethod();
        if (controllerMethods == null || controllerMethods.isEmpty()) {
            sendResponse(exchange, 404, "Not Found");
            return;
        }
        
        Method targetMethod = null;
        //遍历寻找符合的方法
        for (Map.Entry<HttpUrl, Method> entry : controllerMethods.entrySet()) {
            HttpUrl httpUrl = entry.getKey();
            if (httpUrl.getType() == type && matchPath(httpUrl.getUrl(), path)) {
                targetMethod = entry.getValue();
                break;
            }
        }
        
        if (targetMethod == null) {
            sendResponse(exchange, 404, "Not Found");
            return;
        }

        //TODO加入参数自动注入逻辑
        
        try {
            //执行目标方法
            Object result = targetMethod.invoke(controller.getController());
            String response = result != null ? result.toString() : "";
            sendResponse(exchange, 200, response);
        } catch (Exception e) {
            sendResponse(exchange, 500, "Internal Server Error");
        }
    }
    
    private HttpUrl.Type convertToHttpUrlType(String method) {
        if (method == null) return null;
        switch (method.toUpperCase()) {
            case "GET": return HttpUrl.Type.GET;
            case "POST": return HttpUrl.Type.POST;
            case "PUT": return HttpUrl.Type.PUT;
            case "DELETE": return HttpUrl.Type.DELETE;
            default: return null;
        }
    }

    /**
     * 匹配字符串
     * @param pattern
     * @param path
     * @return
     */
    private boolean matchPath(String pattern, String path) {
        return pattern.equals(path);
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
