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

    public static boolean delete(String filePath) {
        logger.debug("删除文件: {}", filePath);
        try {
            Path path = Paths.get(filePath).normalize();
            boolean deleted = Files.deleteIfExists(path);
            if (deleted) {
                logger.debug("文件删除成功: {}", path);
            } else {
                logger.warn("文件不存在，无需删除: {}", path);
            }
            return deleted;
        } catch (IOException e) {
            logger.error("文件删除失败: {}", filePath, e);
            return false;
        }
    }

}
