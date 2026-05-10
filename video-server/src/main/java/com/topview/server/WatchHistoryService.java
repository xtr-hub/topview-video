package com.topview.server;

import com.topview.entity.Video;
import com.topview.result.PageResult;
import com.topview.result.Result;

public interface WatchHistoryService {
    Result addToHistory(Long videoId);

    Result<PageResult<Video>> listHistory(int page, int size);
}
