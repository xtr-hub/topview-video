package com.topview.message;

import java.io.Serializable;

public class CacheRebuildMessage implements Serializable {

    public enum Type {
        SORT_CACHE,
        DETAIL_HASH,
        GROUP_COMPUTE
    }

    private Type type;
    private long groupId;
    private String sort;
    private long timestamp;

    public CacheRebuildMessage() {}

    public CacheRebuildMessage(Type type, long groupId, String sort) {
        this.type = type;
        this.groupId = groupId;
        this.sort = sort;
        this.timestamp = System.currentTimeMillis();
    }

    public static CacheRebuildMessage sortCache(long groupId, String sort) {
        return new CacheRebuildMessage(Type.SORT_CACHE, groupId, sort);
    }

    public static CacheRebuildMessage detailHash() {
        return new CacheRebuildMessage(Type.DETAIL_HASH, 0, null);
    }

    public static CacheRebuildMessage groupCompute(long userId) {
        return new CacheRebuildMessage(Type.GROUP_COMPUTE, userId, null);
    }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }

    public long getGroupId() { return groupId; }
    public void setGroupId(long groupId) { this.groupId = groupId; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "CacheRebuildMessage{type=" + type + ", groupId=" + groupId + ", sort='" + sort + "', timestamp=" + timestamp + "}";
    }
}
