package com.topview.controller;

import com.topview.annotation.*;
import com.topview.dto.CommentDTO;
import com.topview.entity.Video;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.service.CommentService;
import com.topview.server.VideoServer;
import com.topview.vo.CommentVO;
import com.topview.vo.UploadVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestController("/api/video")
public class VideoController {

    private static final Logger logger = LoggerFactory.getLogger(VideoController.class);

    @Autowired
    private VideoServer videoServer;

    @Autowired
    private CommentService commentService;

    //框架自动解析multipart请求并注入ParseResult
    @PostMapping("/upload")
    public Result<UploadVO> upload(ParseResult parse) {
        logger.info("收到视频上传请求");
        if (parse == null) {
            logger.error("ParseResult为空，可能是请求格式不正确");
            return Result.error("请求格式不正确，请确保使用multipart/form-data格式");
        }
        Result<UploadVO> result = videoServer.upload(parse);
        logger.info("视频上传处理完成: {}", result.getCode() == 1 ? "成功" : "失败 - " + result.getMsg());
        return result;
    }

    @GetMapping("/list")
    public Result<PageResult<Video>> queryListVideo(@RequestParam("page")Integer page,
                                               @RequestParam("size")Integer size,
                                               @RequestParam("sort")String sort){
        return videoServer.queryListVideo(page, size, sort);
    }

    @PostMapping("/{video_id}/comment")
    public Result<CommentVO> publishComment(@PathVariable("video_id") long videoId,
                                             @RequestBody("commentDTO") CommentDTO dto) {
        logger.info("收到发表评论请求，视频ID: {}", videoId);
        return commentService.publishComment(videoId, dto);
    }

    @PostMapping("/{video_id}/comment/reply")
    public Result<CommentVO> replyComment(@PathVariable("video_id") long videoId,
                                           @RequestBody("commentDTO") CommentDTO dto) {
        logger.info("收到回复评论请求，视频ID: {}", videoId);
        return commentService.replyComment(videoId, dto);
    }

    @GetMapping("/{video_id}/comments")
    public Result<PageResult<CommentVO>> listComments(@PathVariable("video_id") long videoId,
                                                        @RequestParam("page") Integer page,
                                                        @RequestParam("size") Integer size) {
        logger.info("收到获取评论列表请求，视频ID: {}", videoId);
        return commentService.listComments(videoId, page, size);
    }
}
