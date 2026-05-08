package com.topview.server;

import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.vo.AdminCommentVO;
import com.topview.vo.AdminStatsVO;
import com.topview.vo.UserVO;

public interface AdminService {
    Result<AdminStatsVO> getStats();

    Result<PageResult<com.topview.entity.Video>> listVideos(Integer page, Integer size, Byte status, String keyword);

    Result<Void> updateVideoStatus(Long videoId, Byte status);

    Result<PageResult<UserVO>> listUsers(Integer page, Integer size, String keyword);

    Result<Void> updateUserRole(Long userId, Byte role);

    Result<PageResult<AdminCommentVO>> listComments(Integer page, Integer size, String keyword);
}
