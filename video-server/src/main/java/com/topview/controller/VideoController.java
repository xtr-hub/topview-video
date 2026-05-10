package com.topview.controller;

import com.topview.annotation.*;
import com.topview.context.BaseContext;
import com.topview.dto.CommentDTO;
import com.topview.entity.Video;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.CommentService;
import com.topview.server.VideoCollectionService;
import com.topview.server.VideoLikeService;
import com.topview.server.VideoServer;
import com.topview.vo.CommentVO;
import com.topview.vo.UploadVO;

import java.util.List;

@RequestController("/api/video")
public class VideoController {

    @Autowired
    private VideoServer videoServer;

    @Autowired
    private CommentService commentService;

    @Autowired
    private VideoLikeService videoLikeService;

    @Autowired
    private VideoCollectionService videoCollectionService;

    //框架自动解析multipart请求并注入ParseResult
    @PostMapping("/upload")
    public Result<UploadVO> upload(ParseResult parse) {
        if (parse == null) {
            return Result.error("请求格式不正确，请确保使用multipart/form-data格式");
        }
        return videoServer.upload(parse);
    }

    @GetMapping("/list")
    public Result<PageResult<Video>> queryListVideo(@RequestParam("page")Integer page,
                                               @RequestParam("size")Integer size,
                                               @RequestParam("sort")String sort){
        return videoServer.queryListVideo(page, size, sort);
    }

    @GetMapping("/{video_id}")
    public Result<Video> getDetail(@PathVariable("video_id") long videoId){
        return videoServer.queryVideo(videoId);
    }

    @PostMapping("/{video_id}/comment")
    public Result<CommentVO> publishComment(@PathVariable("video_id") long videoId,
                                             @RequestBody("commentDTO") CommentDTO dto) {
        return commentService.publishComment(videoId, dto);
    }

    @PostMapping("/{video_id}/comment/reply")
    public Result<CommentVO> replyComment(@PathVariable("video_id") long videoId,
                                           @RequestBody("commentDTO") CommentDTO dto) {
        return commentService.replyComment(videoId, dto);
    }

    @GetMapping("/{video_id}/comments")
    public Result<PageResult<CommentVO>> listComments(@PathVariable("video_id") long videoId,
                                                        @RequestParam("page") int page,
                                                        @RequestParam("size") int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        return commentService.listComments(videoId, page, size);
    }

    @DeleteMapping("/{video_id}")
    public Result<Void> delete(@PathVariable("video_id") long videoId) {
        return videoServer.deleteVideo(videoId);
    }

    @PutMapping("/{video_id}")
    public Result<Video> update(@PathVariable("video_id") long videoId,
                                 @RequestParam("videoName") String videoName,
                                 ParseResult parse) {
        return videoServer.updateVideo(videoId, videoName, parse);
    }

    @GetMapping("/recommend")
    public Result<List<Video>> getRecommends(@RequestParam("page") int page,
                                             @RequestParam("size") int size){
        Long userId = BaseContext.getCurrentId();
        return videoServer.getRecommends(userId, page, size);
    }

    @PostMapping("/{video_id}/like")
    public Result like(@PathVariable("video_id") long videoId) {
        return videoLikeService.like(videoId);
    }

    @DeleteMapping("/{video_id}/like")
    public Result cancelLike(@PathVariable("video_id") long videoId) {
        return videoLikeService.cancelLike(videoId);
    }

    @PostMapping("/{video_id}/collect")
    public Result collect(@PathVariable("video_id") long videoId) {
        return videoCollectionService.collect(videoId);
    }

    @DeleteMapping("/{video_id}/collect")
    public Result cancelCollect(@PathVariable("video_id") long videoId) {
        return videoCollectionService.cancelCollect(videoId);
    }
}
