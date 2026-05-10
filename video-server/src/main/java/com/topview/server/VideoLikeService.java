package com.topview.server;

import com.topview.result.Result;

public interface VideoLikeService {
    Result like(Long videoId);

    Result cancelLike(Long videoId);
}
