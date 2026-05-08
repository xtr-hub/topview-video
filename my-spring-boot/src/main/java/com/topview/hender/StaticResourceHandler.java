package com.topview.hender;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 静态资源处理器，用于服务 uploads 目录下的文件。
 */
public class StaticResourceHandler implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(StaticResourceHandler.class);

    private static final Map<String, String> MIME_TYPES = new HashMap<>();
    static {
        MIME_TYPES.put(".jpg", "image/jpeg");
        MIME_TYPES.put(".jpeg", "image/jpeg");
        MIME_TYPES.put(".png", "image/png");
        MIME_TYPES.put(".gif", "image/gif");
        MIME_TYPES.put(".webp", "image/webp");
        MIME_TYPES.put(".mp4", "video/mp4");
        MIME_TYPES.put(".webm", "video/webm");
        MIME_TYPES.put(".avi", "video/x-msvideo");
        MIME_TYPES.put(".css", "text/css");
        MIME_TYPES.put(".js", "application/javascript");
        MIME_TYPES.put(".json", "application/json");
        MIME_TYPES.put(".html", "text/html");
        MIME_TYPES.put(".ico", "image/x-icon");
    }

    private final String baseDir;

    public StaticResourceHandler(String baseDir) {
        this.baseDir = baseDir;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        // 根据请求路径前缀计算实际文件路径
        String relative;
        if (path.startsWith("/uploads/")) {
            relative = path.substring("/uploads/".length());
        } else if (path.startsWith("/static/")) {
            relative = path.substring("/static/".length());
        } else if (path.startsWith("/image/")) {
            relative = path.substring("/image/".length());
        } else {
            relative = path.substring(1);
        }

        // 安全检查：防止路径穿越
        if (relative.contains("..") || relative.isEmpty()) {
            logger.warn("非法静态资源请求: {}", path);
            exchange.sendResponseHeaders(403, 0);
            exchange.close();
            return;
        }

        Path filePath = Paths.get(baseDir, relative).normalize();
        logger.debug("静态资源请求: {} -> {}", path, filePath);

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            logger.debug("静态资源不存在: {}", filePath);
            exchange.sendResponseHeaders(404, 0);
            exchange.close();
            return;
        }

        String contentType = getContentType(filePath);
        byte[] data = Files.readAllBytes(filePath);

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "public, max-age=86400");
        exchange.sendResponseHeaders(200, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
        logger.debug("静态资源响应: {} ({} bytes, {})", path, data.length, contentType);
    }

    private String getContentType(Path filePath) {
        String fileName = filePath.getFileName().toString().toLowerCase();
        int dot = fileName.lastIndexOf(".");
        if (dot > 0) {
            String ext = fileName.substring(dot);
            return MIME_TYPES.getOrDefault(ext, "application/octet-stream");
        }
        return "application/octet-stream";
    }
}
