package com.topview.controller;

import com.topview.annotation.*;
import com.topview.result.Result;
import com.topview.service.CommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestController("/api/comment")
public class CommentController {

    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);

    @Autowired
    private CommentService commentService;

    @PostMapping("/{comment_id}/like")
    public Result likeComment(@PathVariable("comment_id") long commentId) {
        logger.info("收到点赞评论请求，评论ID: {}", commentId);
        return commentService.likeComment(commentId);
    }

    @DeleteMapping("/{comment_id}")
    public Result deleteComment(@PathVariable("comment_id") long commentId) {
        logger.info("收到删除评论请求，评论ID: {}", commentId);
        return commentService.deleteComment(commentId);
    }
}
