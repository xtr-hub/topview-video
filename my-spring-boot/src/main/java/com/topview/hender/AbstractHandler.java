package com.topview.hender;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.topview.annotation.RequestParam;
import com.topview.annotation.RequestBody;
import com.topview.model.AbstractController;
import com.topview.model.HttpUrl;
import com.topview.model.ParseResult;
import com.topview.util.MultipartParser;
import com.topview.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import static java.net.URLDecoder.decode;

/**
 * 路由器,负责分发url
 */
public class AbstractHandler implements HttpHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(AbstractHandler.class);

    private AbstractController controller;


    public AbstractHandler(AbstractController controller) {
        this.controller = controller;
    }

    //核心：路由分发逻辑
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestMethod = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        
        logger.debug("收到请求: {} {}", requestMethod, path);

        HttpUrl.Type type = convertToHttpUrlType(requestMethod);
        if (type == null) {
            logger.warn("不支持的请求方法: {}", requestMethod);
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain");
            return;
        }

        HttpUrl requestUrl = new HttpUrl(path, type);
        Method targetMethod = controller.getMethod(requestUrl);

        if (targetMethod == null) {
            logger.warn("未找到匹配的处理器: {}", path);
            sendResponse(exchange, 404, "Not Found", "text/plain");
            return;
        }
        
        logger.debug("匹配到处理方法: {}.{}", targetMethod.getDeclaringClass().getSimpleName(), targetMethod.getName());

        HttpUrl matchedUrl = findMatchedUrl(requestUrl);
        Map<String, String> pathParams = extractPathParams(path, matchedUrl);
        Object[] args = getArgs(exchange, targetMethod, type, pathParams);

        try {
            String controllerName = controller.getControllerName(matchedUrl);
            Object targetController = controller.getController(controllerName);
            Object result;
            if(args.length != 0) {
                result = targetMethod.invoke(targetController, args);
            }else{
                result = targetMethod.invoke(targetController);
            }
            String response = JsonUtil.toJson(result);
            logger.debug("请求处理成功，返回结果");
            sendResponse(exchange, 200, response, "application/json");
        } catch (Exception e) {
            logger.error("请求处理失败: {}", path, e);
            sendResponse(exchange, 500, "Internal Server Error", "text/plain");
        }
    }

    private HttpUrl findMatchedUrl(HttpUrl requestUrl) {
        Method method = controller.getMethod(requestUrl);
        if (method != null) {
            for (Map.Entry<HttpUrl, Method> entry : controller.getControllerMethod().entrySet()) {
                if (entry.getValue() == method) {
                    return entry.getKey();
                }
            }
        }
        return requestUrl;
    }

    private Map<String, String> extractPathParams(String actualPath, HttpUrl requestUrl) {
        Map<String, String> pathParams = new HashMap<>();
        String pattern = controller.getUrlPattern(requestUrl);

        if (pattern == null || !pattern.contains("{")) {
            return pathParams;
        }

        String[] patternParts = pattern.split("/");
        String[] actualParts = actualPath.split("/");

        for (int i = 0; i < patternParts.length && i < actualParts.length; i++) {
            if (patternParts[i].startsWith("{") && patternParts[i].endsWith("}")) {
                String paramName = patternParts[i].substring(1, patternParts[i].length() - 1);
                pathParams.put(paramName, actualParts[i]);
            }
        }

        return pathParams;
    }

    //参数注入，思路是先从url或者body中获取以参数名为主键，以String值为v的map集合，然后遍历方法参数逐个注入，
    //目前只支持基本类型，如果有复杂的类型需要传，那么请使用httpExchange作为参数
    private Object[] getArgs(HttpExchange exchange, Method targetMethod, HttpUrl.Type type, Map<String, String> pathParams) {
        Class<?>[] paramTypes = targetMethod.getParameterTypes();
        if (paramTypes.length == 0) {
            return new Object[0];
        }
    
        Object[] args = new Object[paramTypes.length];
            
        String body = null;
        Map<String, String> params;
        ParseResult parseResult = null;  // 用于存储解析后的multipart数据
        
        boolean isMultipart = false;
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType != null && contentType.startsWith("multipart/form-data")) {//我去了，这里是大坑，后面的如果这个操作了流后面的getAllBytes就会报错，因为这个流只能读一次
            isMultipart = true;
            // 如果是multipart请求，直接解析成ParseResult
            try {
                parseResult = MultipartParser.parse(exchange);
                logger.debug("multipart请求解析成功");
            } catch (IOException e) {
                logger.error("multipart请求解析失败", e);
            }
        }
        
        switch (type) {
            case GET -> {
                String query = exchange.getRequestURI().getQuery();
                params = parseQueryString(query);
            }
            case POST, PUT -> {
                if (!isMultipart) {
                    try {
                        body = readRequestBody(exchange);
                        params = parseJsonBody(body);
                    } catch (Exception e) {
                        e.printStackTrace();
                        params = new HashMap<>();
                    }
                } else {
                    params = new HashMap<>();
                }
            }
            default -> params = new HashMap<>();
        }
            
        if (pathParams != null && !pathParams.isEmpty()) {
            params.putAll(pathParams);
        }
            
        Parameter[] parameters = targetMethod.getParameters();
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> paramType = paramTypes[i];
            if (paramType == HttpExchange.class) {
                args[i] = exchange;
            } else if (paramType == ParseResult.class) {
                // 如果参数类型是ParseResult，直接注入解析结果
                args[i] = parseResult;
            } else if (parameters[i].isAnnotationPresent(RequestBody.class)) {
                if (body != null && !body.isEmpty()) {
                    try {
                        if (isSimpleType(paramType)) {
                            String paramName = getParamName(parameters[i], i);
                            args[i] = extractValueFromJson(body, paramName, paramType);
                        } else {
                            args[i] = JsonUtil.convert(body, paramType);
                        }
                    } catch (Exception e) {
                        args[i] = getDefaultValue(paramType);
                    }
                } else {
                    args[i] = getDefaultValue(paramType);
                }
            } else if (isSimpleType(paramType)) {
                String paramName = getParamName(parameters[i], i);
                args[i] = getParamValue(params, paramName, paramType);
            } else {
                args[i] = null;
            }
        }
            
        return args;
    }
    
    private boolean isSimpleType(Class<?> type) {
        return type == String.class || 
               type == int.class || type == Integer.class ||
               type == long.class || type == Long.class ||
               type == double.class || type == Double.class ||
               type == float.class || type == Float.class ||
               type == boolean.class || type == Boolean.class ||
               type == short.class || type == Short.class ||
               type == byte.class || type == Byte.class;
    }

    private String getParamName(Parameter parameter, int index) {
        // 优先从 @RequestParam 获取
        if (parameter.isAnnotationPresent(RequestParam.class)) {
            RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
            String value = requestParam.value();
            if (!value.isEmpty()) {
                return value;
            }
        }

        // 从 @PathVariable 获取
        if (parameter.isAnnotationPresent(com.topview.annotation.PathVariable.class)) {
            com.topview.annotation.PathVariable pathVariable = parameter.getAnnotation(com.topview.annotation.PathVariable.class);
            String value = pathVariable.value();
            if (!value.isEmpty()) {
                return value;
            }
        }

        // 从 @RequestBody 获取（支持指定 JSON 字段名）
        if (parameter.isAnnotationPresent(RequestBody.class)) {
            RequestBody requestBody = parameter.getAnnotation(RequestBody.class);
            String value = requestBody.value();
            if (!value.isEmpty()) {
                return value;
            }
        }

        // 尝试从反射获取参数名（需要 -parameters 编译选项）
        if (parameter.isNamePresent()) {
            return parameter.getName();
        }

        // 降级方案：使用 arg + index
        return "arg" + index;
    }

    private Map<String, String> parseJsonBody(String jsonBody) {
        Map<String, String> params = new HashMap<>();
        if (jsonBody == null || jsonBody.isEmpty()) {
            return params;
        }

        try {
            Map<String, Object> map = JsonUtil.convert(jsonBody, Map.class);
            if (map != null) {
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    params.put(entry.getKey(), entry.getValue() != null ? entry.getValue().toString() : null);
                }
            }
        } catch (Exception e) {
            params = parseQueryString(jsonBody);
        }

        return params;
    }

    private Map<String, String> parseQueryString(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return params;
        }

        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                try {
                    String key = decode(keyValue[0], StandardCharsets.UTF_8);
                    String value = decode(keyValue[1], StandardCharsets.UTF_8);
                    params.put(key, value);
                } catch (Exception e) {
                    params.put(keyValue[0], keyValue[1]);
                }
            }
        }
        return params;
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream inputStream = exchange.getRequestBody();
        Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8);
        StringBuilder builder = new StringBuilder();
        while (scanner.hasNextLine()) {
            builder.append(scanner.nextLine());
        }
        scanner.close();
        return builder.toString();
    }

    //参数名解析完了之后就会吧实际的http请求中的值传到这里，进行转换
    private Object getParamValue(Map<String, String> params, String paramName, Class<?> paramType) {
        String value = params.get(paramName);

        if (value == null) {
            return getDefaultValue(paramType);
        }

        try {
            if (paramType == String.class) {
                return value;
            } else if (paramType == int.class || paramType == Integer.class) {
                return Integer.parseInt(value);
            } else if (paramType == long.class || paramType == Long.class) {
                return Long.parseLong(value);
            } else if (paramType == double.class || paramType == Double.class) {
                return Double.parseDouble(value);
            } else if (paramType == float.class || paramType == Float.class) {
                return Float.parseFloat(value);
            } else if (paramType == boolean.class || paramType == Boolean.class) {
                return Boolean.parseBoolean(value);
            } else if (paramType == short.class || paramType == Short.class) {
                return Short.parseShort(value);
            } else if (paramType == byte.class || paramType == Byte.class) {
                return Byte.parseByte(value);
            }
        } catch (NumberFormatException e) {
            return getDefaultValue(paramType);
        }

        return null;
    }

    //必须进行判断，否则如果RequestBody注释在了String对象上，jackson就会试图将json转换为整个String对象
    private Object extractValueFromJson(String jsonBody, String fieldName, Class<?> paramType) throws Exception {
        try {
            Map<String, Object> map = JsonUtil.convert(jsonBody, Map.class);
            if (map == null || !map.containsKey(fieldName)) {
                return getDefaultValue(paramType);
            }
            
            Object value = map.get(fieldName);
            if (value == null) {
                return getDefaultValue(paramType);
            }
            
            if (paramType == String.class) {
                return value.toString();
            } else if (paramType == int.class || paramType == Integer.class) {
                return value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(value.toString());
            } else if (paramType == long.class || paramType == Long.class) {
                return value instanceof Number ? ((Number) value).longValue() : Long.parseLong(value.toString());
            } else if (paramType == double.class || paramType == Double.class) {
                return value instanceof Number ? ((Number) value).doubleValue() : Double.parseDouble(value.toString());
            } else if (paramType == float.class || paramType == Float.class) {
                return value instanceof Number ? ((Number) value).floatValue() : Float.parseFloat(value.toString());
            } else if (paramType == boolean.class || paramType == Boolean.class) {
                return value instanceof Boolean ? (Boolean) value : Boolean.parseBoolean(value.toString());
            } else if (paramType == short.class || paramType == Short.class) {
                return value instanceof Number ? ((Number) value).shortValue() : Short.parseShort(value.toString());
            } else if (paramType == byte.class || paramType == Byte.class) {
                return value instanceof Number ? ((Number) value).byteValue() : Byte.parseByte(value.toString());
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("无法从 JSON 中提取字段 '" + fieldName + "' 的值");
        }
        return getDefaultValue(paramType);
    }

    private Object getDefaultValue(Class<?> type) {
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0.0;
        if (type == float.class) return 0.0f;
        if (type == boolean.class) return false;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return '\u0000';
        return null;
    }

    private HttpUrl.Type convertToHttpUrlType(String method) {
        if (method == null) return null;
        return switch (method.toUpperCase()) {
            case "GET" -> HttpUrl.Type.GET;
            case "POST" -> HttpUrl.Type.POST;
            case "PUT" -> HttpUrl.Type.PUT;
            case "DELETE" -> HttpUrl.Type.DELETE;
            default -> null;
        };
    }

    /**
     * 匹配字符串
     *
     * @param pattern
     * @param path
     * @return
     */
    private boolean matchPath(String pattern, String path) {
        return pattern.equals(path);
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response, String contentType) throws IOException {
        byte[] bytes = response != null ? response.getBytes(StandardCharsets.UTF_8) : new byte[0];
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}
