package com.topview.controller;

import com.sun.net.httpserver.HttpExchange;
import com.topview.annotation.Autowired;
import com.topview.annotation.PostMapping;
import com.topview.annotation.RequestController;
import com.topview.result.ParseResult;
import com.topview.result.Result;
import com.topview.server.VideoServer;
import com.topview.utils.MultipartParser;
import com.topview.vo.UploadVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@RequestController("/api/video")
public class VideoController {
    
    private static final Logger logger = LoggerFactory.getLogger(VideoController.class);

    @Autowired
    private VideoServer videoServer;

    //框架不支持复杂的视频与图片相关的格式，所以调用者需要手动解析
    @PostMapping("/upload")
    public Result<UploadVO> upload(HttpExchange exchange) {
        logger.info("收到视频上传请求");
        ParseResult parse;
        try {
            parse = MultipartParser.parse(exchange);
            logger.debug("文件解析成功");
        } catch (IOException e) {
            logger.error("文件解析失败", e);
            throw new RuntimeException(e);
        }
        Result<UploadVO> result = videoServer.upload(parse);
        logger.info("视频上传处理完成: {}", result.getCode() == 1 ? "成功" : "失败 - " + result.getMsg());
        return result;
    }
}
