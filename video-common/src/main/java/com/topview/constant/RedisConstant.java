package com.topview.constant;

public class RedisConstant {

    public static String LOGIN_CODE = "login:code:";

    public static long LOGIN_CODE_TTL = 1L;

    public static String USER_TOKEN = "user:token:";

    public static long USER_TOKEN_TTL = 10L;

    public static String VIDEO_LIST = "video:list";

    public static long VIDEO_LIST_TTL = 5L;

    public static String PAGE = "page:";

    public static String SORT = "sort:";

    public static String SIZE = "size:";

    public static String VIDEO_DETAIL_HASH = "video:detail:hash";

    public static String CACHE_REBUILD_TOPIC = "cache:rebuild:topic";

    public static String USER_GROUP = "user:group:";

    public static long USER_GROUP_TTL = 24L;

    public static String CACHE_REBUILD_LOCK = "cache:rebuild:lock:";

    public static String EXCLUDE_VIDEO = "exclude:video:";

    public static long EXCLUDE_VIDEO_TTL = 5L;

    public static String PLAY_COUNT = "play:count";

    public static String VIDEO_LIKE = "video:like:";

    public static String VIDEO_COLLECT = "video:collect:";

    public static String WATCH_HISTORY = "watch:history:";

    public static long WATCH_HISTORY_TTL = 720L; // 30 days

    public static String FOLLOWING_SET = "following:";

    public static String NOTIFY_PREFIX = "notify:";

    public static long CACHE_REBUILD_LOCK_TTL = 30L;

    public static long CACHE_REBUILD_SORT_LOCK_TTL = 5L;

    public static long DEFAULT_GROUP_ID = 0L;
}
