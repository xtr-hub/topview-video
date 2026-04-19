package com.topview.server;

import com.topview.result.ParseResult;
import com.topview.result.Result;
import com.topview.vo.UploadVO;

public interface VideoServer {
    Result<UploadVO> upload(ParseResult parse);
}
