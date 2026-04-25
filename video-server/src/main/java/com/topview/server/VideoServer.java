package com.topview.server;

import com.topview.model.ParseResult;
import com.topview.result.Result;
import com.topview.vo.UploadVO;

public interface VideoServer {
    Result<UploadVO> upload(ParseResult parse);
}
