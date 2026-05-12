package com.topview.server.impl;

import com.topview.annotation.Autowired;
import com.topview.annotation.Service;
import com.topview.constant.RedisConstant;
import com.topview.context.BaseContext;
import com.topview.entity.Comment;
import com.topview.entity.Notification;
import com.topview.entity.User;
import com.topview.entity.Video;
import com.topview.mapper.CommentMapper;
import com.topview.mapper.FollowMapper;
import com.topview.mapper.NotificationMapper;
import com.topview.mapper.UserMapper;
import com.topview.mapper.VideoMapper;
import com.topview.message.CacheRebuildMessage;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.server.AdminService;
import com.topview.util.JsonUtil;
import com.topview.utils.RedisKeyUtil;
import com.topview.vo.AdminCommentVO;
import com.topview.vo.AdminStatsVO;
import com.topview.vo.UserVO;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private FollowMapper followMapper;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheRebuildService cacheRebuildService;
    @Autowired
    private RTopic cacheRebuildTopic;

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

        // 更新缓存
        Video updatedVideo = videoMapper.getById(videoId);
        
        //如果视频之前是已发布状态，更新详情缓存
        if (video.getStatus() != null && video.getStatus() == 1) {
            cacheRebuildService.updateDetailHashEntry(updatedVideo);
        }
        
        //如果视频现在是已发布状态，添加到详情缓存
        if (status != null && status == 1) {
            cacheRebuildService.updateDetailHashEntry(updatedVideo);
        }
        
        //如果视频现在不是已发布状态，从详情缓存中移除
        if (status != null && status != 1) {
            cacheRebuildService.removeFromDetailHash(videoId);
        }

        //触发排序缓存重建
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "latest"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "hot"));
        cacheRebuildTopic.publish(CacheRebuildMessage.sortCache(RedisConstant.DEFAULT_GROUP_ID, "like"));

        //视频审核通过时向作者的关注者发送通知
        if (status != null && status == 1) {
            Long authorId = video.getUserId();
            int offset = 0;
            int batchSize = 100;
            String title = "视频发布";
            String content = "你关注的用户发布了新视频";
            List<User> followers;
            do {
                followers = followMapper.listFollowers(authorId, offset, batchSize);
                if (followers != null && !followers.isEmpty()) {
                    for (User follower : followers) {
                        Notification notification = new Notification();
                        notification.setUserId(follower.getId());
                        notification.setType("video");
                        notification.setTitle(title);
                        notification.setContent(content);
                        notification.setVideoId(videoId);
                        notification.setIsRead((byte) 0);
                        notificationMapper.insert(notification);
                        Long notificationId = notificationMapper.getLatestIdByUserId(follower.getId());
                        if (notificationId != null) {
                            RScoredSortedSet<String> notifySet = redissonClient.getScoredSortedSet(RedisKeyUtil.notifyKey(follower.getId()));
                            notifySet.add(System.currentTimeMillis(), String.valueOf(notificationId));
                        }
                    }
                    offset += followers.size();
                }
            } while (followers != null && followers.size() == batchSize);
        }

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
