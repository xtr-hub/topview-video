package com.topview.server;

import com.topview.entity.Video;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.vo.UploadVO;

public interface VideoServer {
    Result<UploadVO> upload(ParseResult parse);

    Result<PageResult<Video>> queryListVideo(Integer page, Integer size, String sort);

    Result<Video> queryVideo(long videoId);
}
