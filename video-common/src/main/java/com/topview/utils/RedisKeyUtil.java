package com.topview.utils;

import com.topview.constant.RedisConstant;

public final class RedisKeyUtil {

    private RedisKeyUtil() {}

    public static String loginCodeKey(String phone) {
        return RedisConstant.LOGIN_CODE + phone;
    }

    public static String userTokenKey(String token) {
        return RedisConstant.USER_TOKEN + token;
    }

    public static String userGroupKey(Long userId) {
        return RedisConstant.USER_GROUP + userId;
    }

    public static String videoListKey(Long groupId, String sort) {
        return RedisConstant.VIDEO_LIST + ":" + groupId + ":" + RedisConstant.SORT + sort;
    }

    public static String excludeVideoKey(Long groupId) {
        return RedisConstant.EXCLUDE_VIDEO + groupId;
    }

    public static String cacheRebuildLockKey(String resource) {
        return RedisConstant.CACHE_REBUILD_LOCK + resource;
    }

    public static String videoDetailHashKey() {
        return RedisConstant.VIDEO_DETAIL_HASH;
    }

    public static String cacheRebuildTopicKey() {
        return RedisConstant.CACHE_REBUILD_TOPIC;
    }

    public static String playCountKey(){return RedisConstant.PLAY_COUNT;}

    public static String videoLikeKey(Long videoId) {
        return RedisConstant.VIDEO_LIKE + videoId;
    }

    public static String videoCollectKey(Long userId) {
        return RedisConstant.VIDEO_COLLECT + userId;
    }

    public static String watchHistoryKey(Long userId) {
        return RedisConstant.WATCH_HISTORY + userId;
    }

    public static String followingKey(Long userId) {
        return RedisConstant.FOLLOWING_SET + userId;
    }

    public static String notifyKey(Long userId) {
        return RedisConstant.NOTIFY_PREFIX + userId;
    }
}
