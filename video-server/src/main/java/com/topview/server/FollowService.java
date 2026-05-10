package com.topview.server;

import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.vo.UserVO;

public interface FollowService {
    Result follow(Long targetUserId);

    Result unfollow(Long targetUserId);

    Result<PageResult<UserVO>> listFollowing(int page, int size);

    Result<PageResult<UserVO>> listFollowers(int page, int size);

    Result<Boolean> getFollowStatus(Long targetUserId);
}
