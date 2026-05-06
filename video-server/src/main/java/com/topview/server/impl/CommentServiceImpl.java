package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.dto.CommentDTO;
import com.topview.entity.Comment;
import com.topview.mapper.CommentMapper;
import com.topview.mapper.VideoMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.service.CommentService;
import com.topview.vo.CommentVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private static final Logger logger = LoggerFactory.getLogger(CommentServiceImpl.class);

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public Result<CommentVO> publishComment(Long videoId, CommentDTO dto) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        if (dto == null || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            return Result.error("评论内容不能为空");
        }

        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setParentId(null);
        comment.setCreateTime(LocalDateTime.now());

        commentMapper.insert(comment);
        commentMapper.incrementVideoComments(videoId);
        logger.info("发表评论成功，评论ID: {}, 用户ID: {}", comment.getId(), userId);
        return Result.success(toVO(comment));
    }

    @Override
    public Result<CommentVO> replyComment(Long videoId, CommentDTO dto) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }
        if (dto == null || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            return Result.error("回复内容不能为空");
        }
        if (dto.getParentId() == null) {
            return Result.error("请指定回复的评论ID");
        }

        Comment parent = commentMapper.findById(dto.getParentId());
        if (parent == null) {
            return Result.error("被回复的评论不存在");
        }
        if (!parent.getVideoId().equals(videoId)) {
            return Result.error("评论不属于该视频");
        }

        Comment comment = new Comment();
        comment.setVideoId(videoId);
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId());
        comment.setCreateTime(LocalDateTime.now());

        commentMapper.insert(comment);
        commentMapper.incrementVideoComments(videoId);
        logger.info("回复评论成功，评论ID: {}, 用户ID: {}", comment.getId(), userId);
        return Result.success(toVO(comment));
    }

    @Override
    public Result<PageResult<CommentVO>> listComments(Long videoId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        List<Comment> comments = commentMapper.listByVideoId(videoId, offset, size);
        long total = commentMapper.countByVideoId(videoId);

        List<CommentVO> voList = new ArrayList<>();
        for (Comment c : comments) {
            voList.add(toVO(c));
        }
        return Result.success(new PageResult<>(total, voList));
    }

    @Override
    public Result likeComment(Long commentId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }

        commentMapper.incrementLikeCount(commentId);
        logger.info("点赞评论成功，评论ID: {}, 用户ID: {}", commentId, userId);
        return Result.success();
    }

    @Override
    public Result deleteComment(Long commentId) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            return Result.error("只能删除自己的评论");
        }

        commentMapper.deleteById(commentId);
        commentMapper.decrementVideoComments(comment.getVideoId());
        logger.info("删除评论成功，评论ID: {}, 用户ID: {}", commentId, userId);
        return Result.success();
    }

    private CommentVO toVO(Comment c) {
        CommentVO vo = new CommentVO();
        vo.setId(c.getId());
        vo.setContent(c.getContent());
        vo.setUserId(c.getUserId());
        vo.setUsername(c.getUsername());
        vo.setUserImage(c.getUserImage());
        vo.setLikedCount(c.getLikedCount() != null ? c.getLikedCount() : 0L);
        vo.setParentId(c.getParentId());
        vo.setCreateTime(c.getCreateTime());
        return vo;
    }
}
