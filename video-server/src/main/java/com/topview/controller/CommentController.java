package com.topview.controller;

import com.topview.annotation.*;
import com.topview.result.Result;
import com.topview.server.CommentService;

@RequestController("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/{comment_id}/like")
    public Result likeComment(@PathVariable("comment_id") long commentId) {
        return commentService.likeComment(commentId);
    }

    @DeleteMapping("/{comment_id}")
    public Result deleteComment(@PathVariable("comment_id") long commentId) {
        return commentService.deleteComment(commentId);
    }
}
