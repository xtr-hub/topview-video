package com.topview.utils;

import com.sun.net.httpserver.HttpExchange;
import com.topview.result.FilePart;
import com.topview.result.ParseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 手动解析multipart/from-data文件上传格式，我去，之前以为http协议简单，原来是spring帮我抗下了所有，真自己手动写就知错了
 */
public class MultipartParser {
    
    private static final Logger logger = LoggerFactory.getLogger(MultipartParser.class);
    
    /**
     * 解析结果
     */
    public static ParseResult parse(HttpExchange exchange) throws IOException {
        logger.info("开始解析multipart/form-data请求");
        //先校验是不是文件上传请求
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.startsWith("multipart/form-data")) {//是form而不是from
            logger.warn("请求类型不是multipart/form-data: {}", contentType);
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
        logger.debug("解析到boundary: {}", boundary);
        byte[] boundaryBytes = ("--" + boundary).getBytes(StandardCharsets.UTF_8);
        //获取请求体
        byte[] allBytes = exchange.getRequestBody().readAllBytes();
        logger.debug("读取请求体大小: {} 字节", allBytes.length);

        ParseResult result = new ParseResult();
        //解析
        int pos = 0;
        int partCount = 0;
        while (pos < allBytes.length) {
            int boundaryStart = findBoundary(allBytes, boundaryBytes, pos);
            if (boundaryStart == -1) break;

            int partStart = boundaryStart + boundaryBytes.length;
            int nextBoundary = findBoundary(allBytes, boundaryBytes, partStart);

            if (nextBoundary == -1) {
                nextBoundary = allBytes.length;
            }

            byte[] partBytes = extractPart(allBytes, partStart, nextBoundary);
            if (partBytes == null) {
                pos = nextBoundary;
                continue;
            }

            //找头部
            int headerEnd = findHeaderEnd(partBytes);
            if (headerEnd == -1) {
                pos = nextBoundary;
                continue;
            }

            byte[] headerBytes = new byte[headerEnd];
            System.arraycopy(partBytes, 0, headerBytes, 0, headerEnd);
            String header = new String(headerBytes, StandardCharsets.UTF_8);

            String name = extractParam(header, "name");//获取name=后面的字段名部分
            String filename = extractParam(header, "filename");//文件部分特有

            int contentStart = headerEnd + 4;//+4是因为要跳过换行
            int contentEnd = partBytes.length;

            if (contentEnd > 2 && partBytes[contentEnd - 2] == '\r' && partBytes[contentEnd - 1] == '\n') {
                contentEnd -= 2;
            }

            if (filename == null) {
                String content = new String(partBytes, contentStart, contentEnd - contentStart, StandardCharsets.UTF_8);
                result.getFields().put(name, content.trim());//不能用toString否则会保留空格
                logger.debug("解析到表单字段: {}", name);
            } else {
                byte[] fileData = new byte[contentEnd - contentStart];
                System.arraycopy(partBytes, contentStart, fileData, 0, fileData.length);

                String contentTypeHeader = extractContentType(header);
                result.getFiles().put(name, new FilePart(filename, contentTypeHeader, fileData));
                logger.debug("解析到文件: {}, 大小: {} 字节", filename, fileData.length);
                partCount++;
            }

            pos = nextBoundary;
        }
        logger.info("解析完成，共解析 {} 个字段，{} 个文件", result.getFields().size(), partCount);
        return result;
    }

    private static int findBoundary(byte[] data, byte[] boundary, int start) {
        for (int i = start; i <= data.length - boundary.length; i++) {
            boolean match = true;
            for (int j = 0; j < boundary.length; j++) {
                if (data[i + j] != boundary[j]) {
                    match = false;
                    break;
                }
            }
            if (match) return i;
        }
        return -1;
    }

    private static byte[] extractPart(byte[] data, int start, int end) {
        int actualStart = start;
        while (actualStart < end && (data[actualStart] == '\r' || data[actualStart] == '\n')) {
            actualStart++;
        }

        if (actualStart >= end) return null;

        byte[] part = new byte[end - actualStart];
        System.arraycopy(data, actualStart, part, 0, part.length);
        return part;
    }

    private static int findHeaderEnd(byte[] data) {
        for (int i = 0; i <= data.length - 4; i++) {
            if (data[i] == '\r' && data[i + 1] == '\n' && data[i + 2] == '\r' && data[i + 3] == '\n') {
                return i;
            }
        }
        return -1;
    }

    private static String extractContentType(String header) {
        String[] lines = header.split("\r\n");
        for (String line : lines) {
            if (line.toLowerCase().startsWith("content-type:")) {
                return line.substring("content-type:".length()).trim();
            }
        }
        return "application/octet-stream";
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
