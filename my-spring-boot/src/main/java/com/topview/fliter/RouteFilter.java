package com.topview.fliter;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import com.topview.model.AbstractController;
import com.topview.model.HttpUrl;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 框架内置路由检查 Filter，注册在所有业务 Filter 之前。
 * 当路由不存在时直接返回 404，避免业务 Filter 对不存在的路由执行不必要的校验逻辑。
 */
public class RouteFilter extends Filter {

    private final AbstractController abstractController;

    public RouteFilter(AbstractController abstractController) {
        this.abstractController = abstractController;
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        HttpUrl.Type type = convertType(method);
        if (type != null && abstractController.getMethod(new HttpUrl(path, type)) == null) {
            exchange.getResponseHeaders().set("Content-Type", "text/plain;charset=utf-8");
            byte[] bytes = "Not Found".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            return;
        }

        chain.doFilter(exchange);
    }

    @Override
    public String description() {
        return "检查路由是否存在";
    }

    private HttpUrl.Type convertType(String method) {
        return switch (method.toUpperCase()) {
            case "GET" -> HttpUrl.Type.GET;
            case "POST" -> HttpUrl.Type.POST;
            case "PUT" -> HttpUrl.Type.PUT;
            case "DELETE" -> HttpUrl.Type.DELETE;
            default -> null;
        };
    }
}
