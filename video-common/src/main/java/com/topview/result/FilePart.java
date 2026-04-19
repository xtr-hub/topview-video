package com.topview.result;

/**
 * 这个是文件上传格式的文件部分,包含文件类型与文件名，当然还有文件本体
 */
public class FilePart {

    private String filename;

    private String contentType;

    private byte[] data;


    public FilePart() {
    }

    public FilePart(String filename, String contentType, byte[] data) {
        this.filename = filename;
        this.contentType = contentType;
        this.data = data;
    }

    /**
     * 获取
     * @return filename
     */
    public String getFilename() {
        return filename;
    }

    /**
     * 设置
     * @param filename
     */
    public void setFilename(String filename) {
        this.filename = filename;
    }

    /**
     * 获取
     * @return contentType
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * 设置
     * @param contentType
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * 获取
     * @return data
     */
    public byte[] getData() {
        return data;
    }

    /**
     * 设置
     * @param data
     */
    public void setData(byte[] data) {
        this.data = data;
    }

    public String toString() {
        return "FilePart{filename = " + filename + ", contentType = " + contentType + ", data = " + data + "}";
    }
}
