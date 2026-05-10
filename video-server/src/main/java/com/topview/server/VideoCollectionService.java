package com.topview.server;

import com.topview.result.PageResult;
import com.topview.result.Result;

public interface VideoCollectionService {
    Result collect(Long videoId);

    Result cancelCollect(Long videoId);

    Result<PageResult> listFavorites(int page, int size);
}
