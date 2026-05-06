package com.topview.service;

import com.topview.dto.CommentDTO;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.vo.CommentVO;

public interface CommentService {

    Result<CommentVO> publishComment(Long videoId, CommentDTO dto);

    Result<CommentVO> replyComment(Long videoId, CommentDTO dto);

    Result<PageResult<CommentVO>> listComments(Long videoId, Integer page, Integer size);

    Result likeComment(Long commentId);

    Result deleteComment(Long commentId);
}
