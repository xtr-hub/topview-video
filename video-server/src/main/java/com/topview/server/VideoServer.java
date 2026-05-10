package com.topview.server;

import com.topview.entity.Video;
import com.topview.model.ParseResult;
import com.topview.result.PageResult;
import com.topview.result.Result;
import com.topview.vo.UploadVO;

import java.util.List;

public interface VideoServer {
    Result<UploadVO> upload(ParseResult parse);

    Result<PageResult<Video>> queryListVideo(Integer page, Integer size, String sort);

    Result<Video> queryVideo(long videoId);

    Result<Void> deleteVideo(long videoId);

    Result<Video> updateVideo(long videoId, String videoName, ParseResult parseResult);

    Result<List<Video>> getRecommends(Long userId, int page, int size);

    Result<PageResult<Video>> listMyVideos(int page, int size);
}
