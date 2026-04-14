package com.topview.model;

public class HttpUrl {
    public HttpUrl() {
    }

    public HttpUrl(String url, Type type) {
        this.url = url;
        this.type = type;
    }

    /**
     * 获取
     * @return url
     */
    public String getUrl() {
        return url;
    }

    /**
     * 设置
     * @param url
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * 获取
     * @return type
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置
     * @param type
     */
    public void setType(Type type) {
        this.type = type;
    }

    public String toString() {
        return "HttpUrl{url = " + url + ", type = " + type + "}";
    }

    //重要!重写hashcode与equals
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HttpUrl httpUrl = (HttpUrl) o;
        return type == httpUrl.type && url.equals(httpUrl.url);
    }

    @Override
    public int hashCode() {
        int result = url.hashCode();
        result = 31 * result + type.hashCode();
        return result;
    }

    public enum Type {
        POST,
        PUT,
        DELETE,
        GET;
    }
    private String url;
    private Type type;
}
