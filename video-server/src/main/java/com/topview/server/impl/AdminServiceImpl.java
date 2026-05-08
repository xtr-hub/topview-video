package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.context.BaseContext;
import com.topview.entity.Comment;
import com.topview.entity.User;
import com.topview.entity.Video;
import com.topview.mapper.CommentMapper;
import com.topview.mapper.UserMapper;
import com.topview.mapper.VideoMapper;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.AdminService;
import com.topview.util.JsonUtil;
import com.topview.vo.AdminCommentVO;
import com.topview.vo.AdminStatsVO;
import com.topview.vo.UserVO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public Result<AdminStatsVO> getStats() {
        Long currentUserId = BaseContext.getCurrentId();
        if (!isAdmin(currentUserId)) {
            return Result.error("需要管理员权限");
        }

        AdminStatsVO stats = new AdminStatsVO();
        stats.setVideoCount(videoMapper.countAllVideos());
        stats.setUserCount(userMapper.countAllUsers());
        stats.setCommentCount(commentMapper.countAllComments());
        List<Video> allVideos = videoMapper.listAllPublished();
        long totalPlayCount = 0;
        if (allVideos != null) {
            for (Video v : allVideos) {
                if (v.getPlayCount() != null) {
                    totalPlayCount += v.getPlayCount();
                }
            }
        }
        stats.setTotalPlayCount(totalPlayCount);

        return Result.success(stats);
    }

    @Override
    public Result<PageResult<Video>> listVideos(Integer page, Integer size, Byte status, String keyword) {
        Long currentUserId = BaseContext.getCurrentId();
        if (!isAdmin(currentUserId)) {
            return Result.error("需要管理员权限");
        }

        if (page < 1) page = 1;
        if (size < 1) size = 10;
        int offset = (page - 1) * size;

        List<Video> videos = videoMapper.listAllForAdmin(offset, size, status, keyword);
        Long total = videoMapper.countAllVideos();

        return Result.success(new PageResult<>(total, videos));
    }

    @Override
    public Result<Void> updateVideoStatus(Long videoId, Byte status) {
        Long currentUserId = BaseContext.getCurrentId();
        if (!isAdmin(currentUserId)) {
            return Result.error("需要管理员权限");
        }

        Video video = videoMapper.getById(videoId);
        if (video == null) {
            return Result.error("视频不存在");
        }

        Video updateVideo = new Video();
        updateVideo.setId(videoId);
        updateVideo.setStatus(status);
        updateVideo.setUpdateTime(LocalDateTime.now());
        videoMapper.update(updateVideo);

        logger.info("管理员审核视频，视频ID: {}, 新状态: {}", videoId, status);
        return Result.success();
    }

    @Override
    public Result<PageResult<UserVO>> listUsers(Integer page, Integer size, String keyword) {
        Long currentUserId = BaseContext.getCurrentId();
        if (!isAdmin(currentUserId)) {
            return Result.error("需要管理员权限");
        }

        if (page < 1) page = 1;
        if (size < 1) size = 10;
        int offset = (page - 1) * size;

        List<User> users = userMapper.listAllUsers(offset, size, keyword);
        Long total = userMapper.countAllUsers();

        List<UserVO> voList = new ArrayList<>();
        for (User u : users) {
            UserVO vo = new UserVO();
            JsonUtil.copyToTargetObject(u, vo);
            voList.add(vo);
        }

        return Result.success(new PageResult<>(total, voList));
    }

    @Override
    public Result<Void> updateUserRole(Long userId, Byte role) {
        Long currentUserId = BaseContext.getCurrentId();
        if (!isAdmin(currentUserId)) {
            return Result.error("需要管理员权限");
        }

        User user = userMapper.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setRole(role);
        userMapper.update(updateUser);

        logger.info("管理员修改用户角色，用户ID: {}, 新角色: {}", userId, role);
        return Result.success();
    }

    @Override
    public Result<PageResult<AdminCommentVO>> listComments(Integer page, Integer size, String keyword) {
        Long currentUserId = BaseContext.getCurrentId();
        if (!isAdmin(currentUserId)) {
            return Result.error("需要管理员权限");
        }

        if (page < 1) page = 1;
        if (size < 1) size = 10;
        int offset = (page - 1) * size;

        List<Comment> comments = commentMapper.listAllComments(offset, size, keyword);
        Long total = commentMapper.countAllComments();

        List<AdminCommentVO> voList = new ArrayList<>();
        for (Comment c : comments) {
            AdminCommentVO vo = commentToVO(c);
            voList.add(vo);
        }

        return Result.success(new PageResult<>(total, voList));
    }

    private AdminCommentVO commentToVO(Comment c) {
        AdminCommentVO vo = new AdminCommentVO();
        vo.setId(c.getId());
        vo.setContent(c.getContent());
        vo.setUserId(c.getUserId());
        vo.setUsername(c.getUsername());
        vo.setUserImage(c.getUserImage());
        vo.setVideoId(c.getVideoId());
        vo.setLikedCount(c.getLikedCount() != null ? c.getLikedCount() : 0L);
        vo.setCreateTime(c.getCreateTime());

        Video video = videoMapper.getById(c.getVideoId());
        if (video != null) {
            vo.setVideoName(video.getVideoName());
        }

        return vo;
    }

    private boolean isAdmin(Long userId) {
        if (userId == null) return false;
        User user = userMapper.getById(userId);
        return user != null && user.getRole() == 1;
    }
}
