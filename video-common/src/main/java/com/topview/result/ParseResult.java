package com.topview.result;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传标准格式响应结果,包含两部分文件部分与字段部分
 */
public class ParseResult {
    //这个是字段，不含文件
    private Map<String, String> fields = new HashMap<>();

    //这个是文件部分
    private Map<String, FilePart> files = new HashMap<>();

    public ParseResult() {
    }

    public ParseResult(Map<String, String> fields, Map<String, FilePart> files) {
        this.fields = fields;
        this.files = files;
    }

    /**
     * 获取
     * @return fields
     */
    public Map<String, String> getFields() {
        return fields;
    }

    /**
     * 设置
     * @param fields
     */
    public void setFields(Map<String, String> fields) {
        this.fields = fields;
    }

    /**
     * 获取
     * @return files
     */
    public Map<String, FilePart> getFiles() {
        return files;
    }

    /**
     * 设置
     * @param files
     */
    public void setFiles(Map<String, FilePart> files) {
        this.files = files;
    }

    public String toString() {
        return "ParseResult{fields = " + fields + ", files = " + files + "}";
    }
}
