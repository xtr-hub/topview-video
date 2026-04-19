package com.topview.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtil {
    //自动完成文件夹创建，另外考虑到了非法情况有二次校验
    public static void write(byte[] bytes, String filePath, String fileName) throws IOException {
        Path basePath = Paths.get(filePath).normalize();
        Path fullPath = basePath.resolve(fileName).normalize();
        if (!fullPath.startsWith(basePath)) {
            throw new IOException("非法的文件名: " + fileName);
        }
        Files.createDirectories(fullPath.getParent());

        Files.write(fullPath, bytes);
    }

}
