package com.easylive.entity.constants;

public class Constants {
    public static final String PATH_INNER = "inner";
    public static final String IMAGE_THUMBNAIL_SUFFIX = "_thumbnail.jpg";
    public static final String TS = ".ts";
    public static final String M3U8 = ".m3u8";

    /**
     * redis 键前缀
     */
    public static final String REDIS_KEY_PREFIX = "easylive:";
    public static final String REDIS_KEY_CHECK_CODE = REDIS_KEY_PREFIX + "checkCode:";
    public static final String REDIS_KEY_TOKEN_USER_INFO = REDIS_KEY_PREFIX + "token:userInfo:";

    /**
     * 时间常量（单位：毫秒）
     */
    public static final long ONE_MINUTE_MILLISECOND = 60 * 1000L;
    public static final long ONE_DAY_MILLISECOND = 24 * 60 * ONE_MINUTE_MILLISECOND;

    /**
     * 校验邮箱、密码的正则
     */
    public static final String REGEX_EMAIL = "^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$";
    public static final String REGEX_PASSWORD = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z0-9]{6,16}$";

    /**
     * 用户ID长度
     */
    public static final int USER_ID_LENGTH = 10;

    /**
     * 登录 token 有效期（毫秒）
     */
    public static final long LOGIN_TOKEN_EXPIRE = 3 * 24 * 60 * Constants.ONE_MINUTE_MILLISECOND;

    /**
     * 一级分类的父分类ID
     */
    public static final Integer CATEGORY_TOP_PARENT_ID = 0;

    /**
     * 分类缓存 key（二级树结构，不自动过期）
     */
    public static final String REDIS_KEY_CATEGORY_LIST = REDIS_KEY_PREFIX + "category:list";
}

