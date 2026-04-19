package com.topview.utils;

import com.sun.net.httpserver.HttpExchange;
import com.topview.result.FilePart;
import com.topview.result.ParseResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 手动解析multipart/from-data文件上传格式，我去，之前以为http协议简单，原来是spring帮我抗下了所有，真自己手动写就知错了
 */
public class MultipartParser {
    /**
     * 解析结果
     */
    public static ParseResult parse(HttpExchange exchange) throws IOException {
        //先校验是不是文件上传请求
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.startsWith("multipart/form-data")) {//是form而不是from
            throw new IllegalArgumentException("请传入文件上传的请求");
        }
        /*
        multipart/from-data实际格式：
        POST /api/video/upload HTTP/1.1
        Content-Type: multipart/form-data; boundary=----ABC123

        ------ABC123
        Content-Disposition: form-data; name="video_name"

        我的视频
        ------ABC123
        Content-Disposition: form-data; name="video"; filename="test.mp4"
        Content-Type: video/mp4

        [视频的二进制数据...]
        ------ABC123--
         */
        //先从请求头获取分隔符
        String boundary = contentType.split("boundary=")[1].replace("\"", "").trim();//有一些浏览器会带上引号（ai是这么说的，我反正没遇到这个情况）
        //获取请求体
        byte[] bytes = exchange.getRequestBody().readAllBytes();
        //按照分隔符切割
        String[] parts = new String(bytes, StandardCharsets.UTF_8).split("--" + boundary);
        ParseResult result = new ParseResult();
        //解析
        for (String part : parts) {
            //这里之所以要判断是否包含"--"是因为结尾的------boundary--多了两横
            if (part.isEmpty() || part.contains("--")) continue;
            //找头部
            int splitPos = part.indexOf("\r\n\r\n");
            if(splitPos == -1) continue;
            String header = part.substring(0, splitPos);
            String content = part.substring(splitPos + 4);//+4是因为要跳过换行
            String name = extractParam(header, "name");//获取name=后面的字段名部分
            String filename = extractParam(header, "filename");//文件部分特有
            if(filename == null){
                result.getFields().put(name, content.trim());//不能用toString否则会保留空格
            }else{
                String contentTypeHeader = header.split("content-Type: ")[1].split("\r\n")[0].trim();
                result.getFiles().put(name, new FilePart(filename, contentTypeHeader, content.getBytes()));
            }
        }
        return result;
    }
    //辅助方法，用于从头部提取参数
    private static String extractParam(String header,
                                       String param) {
        int start = header.indexOf(param + "=\"");
        if(start == -1) return null;
        start += param.length() + 2;
        int end = header.indexOf("\"", start);
        return header.substring(start, end);
    }
}
