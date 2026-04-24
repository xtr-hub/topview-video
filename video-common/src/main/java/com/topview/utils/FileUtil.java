package com.topview.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(FileUtil.class);
    
    //自动完成文件夹创建，另外考虑到了非法情况有二次校验
    public static void write(byte[] bytes, String filePath, String fileName) throws IOException {
        logger.debug("写入文件: {}{}", filePath, fileName);
        Path basePath = Paths.get(filePath).normalize();
        Path fullPath = basePath.resolve(fileName).normalize();
        if (!fullPath.startsWith(basePath)) {
            logger.warn("检测到非法的文件名: {}", fileName);
            throw new IOException("非法的文件名: " + fileName);
        }
        Files.createDirectories(fullPath.getParent());
        Files.write(fullPath, bytes);
        logger.debug("文件写入成功: {}", fullPath.toString());
    }

}
