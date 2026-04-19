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

import java.io.IOException;
import java.io.InputStream;

@RequestController("/api/video")
public class VideoController {

    @Autowired
    private VideoServer videoServer;

    //框架不支持复杂的视频与图片相关的格式，所以调用者需要手动解析
    @PostMapping("/upload")
    public Result<UploadVO> upload(HttpExchange exchange){
        ParseResult parse;
        try {
            parse = MultipartParser.parse(exchange);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return videoServer.upload(parse);
    }
}
