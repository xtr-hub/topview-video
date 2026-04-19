package com.topview.controller;

import com.sun.net.httpserver.HttpExchange;
import com.topview.annotation.PostMapping;
import com.topview.annotation.RequestController;
import com.topview.result.Result;
import com.topview.vo.UploadVO;

@RequestController("/api/video")
public class VideoController {

    //框架不支持复杂的视频与图片相关的格式，所以调用者需要手动解析
    @PostMapping("/upload")
    public Result<UploadVO> upload(HttpExchange exchange){
        return null;
    }
}
