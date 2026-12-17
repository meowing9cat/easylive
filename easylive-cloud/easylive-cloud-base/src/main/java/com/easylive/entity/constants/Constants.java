package com.easylive.entity.constants;

public class Constants {
    public static final String PATH_INNER = "/inner";
    public static final String IMAGE_THUMBNAIL_SUFFIX = "_thumbnail.jpg";
    public static final String TS = ".ts";
    public static final String M3U8 = ".m3u8";

    /**
     * redis 键前缀
     */
    public static final String REDIS_KEY_PREFIX = "easylive:";
    public static final String REDIS_KEY_CHECK_CODE = REDIS_KEY_PREFIX + "checkCode:";
    public static final String REDIS_KEY_TOKEN_USER_INFO = REDIS_KEY_PREFIX + "token:userInfo:";
    public static final String REDIS_KEY_TOKEN_ADMIN_INFO = REDIS_KEY_PREFIX + "token:adminInfo:";

    /**
     * 管理员登录 token 的 Cookie 名称（文件访问无法携带请求头时使用）
     */
    public static final String TOKEN_ADMIN = "adminToken";

    /**
     * web 端用户登录 token 的 Cookie 名称（文件访问无法携带请求头时使用）
     */
    public static final String TOKEN_WEB = "webToken";

    /**
     * 时间常量（单位：毫秒）
     */
    public static final long ONE_MINUTE_MILLISECOND = 60 * 1000L;
    public static final long ONE_DAY_MILLISECOND = 24 * 60 * ONE_MINUTE_MILLISECOND;
    public static final long ONE_WEEK_MILLISECOND = 7 * ONE_DAY_MILLISECOND;

    /**
     * 1MB 的字节数（文件大小限制换算用）
     */
    public static final long ONE_MB = 1024 * 1024L;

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

    /**
     * 系统设置缓存 key（不自动过期）
     */
    public static final String REDIS_KEY_SYS_SETTING = REDIS_KEY_PREFIX + "sysSetting";

    /**
     * 分片上传信息缓存 key（后面拼 用户ID + 上传ID）
     */
    public static final String REDIS_KEY_UPLOAD_FILE_INFO = REDIS_KEY_PREFIX + "uploadFile:";

    /**
     * 待转码分P队列 key（全局队列，不自动过期）
     */
    public static final String REDIS_KEY_VIDEO_PART_TRANSFER_QUEUE = REDIS_KEY_PREFIX + "queue:videoPartTransfer";

    /**
     * 待删除分P队列 key（后面拼 视频ID，7天过期）
     */
    public static final String REDIS_KEY_VIDEO_PART_DEL_QUEUE = REDIS_KEY_PREFIX + "queue:videoPartDel:";

    /**
     * 待处理播放信息队列 key（全局队列，不自动过期）
     */
    public static final String REDIS_KEY_VIDEO_PLAY_QUEUE = REDIS_KEY_PREFIX + "queue:videoPlay";

    /**
     * 分P信息缓存 key（后面拼 分P ID），只缓存文件已生成的分P
     */
    public static final String REDIS_KEY_VIDEO_PART_INFO = REDIS_KEY_PREFIX + "videoPartInfo:";

    /**
     * 分P信息缓存时长（毫秒）
     */
    public static final long VIDEO_PART_INFO_EXPIRE = 30 * ONE_MINUTE_MILLISECOND;

    /**
     * 分P在线设备 zset key（后面拼 分P ID），member 为设备ID，score 为最后播放时间戳
     */
    public static final String REDIS_KEY_VIDEO_PLAY_COUNT = REDIS_KEY_PREFIX + "videoPlayCount:";

    /**
     * 最近被播放过的分P集合 key，member 为分P ID
     */
    public static final String REDIS_KEY_VIDEO_PLAY_PART_ID_LIST = REDIS_KEY_PREFIX + "videoPlayPartIdList";

    /**
     * 分P在线设备缓存时长（毫秒），有新的播放时重新计时
     */
    public static final long VIDEO_PLAY_COUNT_EXPIRE = 30 * ONE_MINUTE_MILLISECOND;

    /**
     * 设备在线心跳超时时间（毫秒），最后播放时间超过该时长的设备视为已离开
     */
    public static final long VIDEO_PLAY_DEVICE_EXPIRE = 8 * 1000L;

    /**
     * 上传文件目录（相对项目文件夹）
     */
    public static final String FILE_FOLDER = "file/";
    public static final String FILE_FOLDER_TEMP = FILE_FOLDER + "temp/";
    public static final String FILE_FOLDER_COVER = FILE_FOLDER + "cover/";
    /**
     * 视频分P目录（相对项目文件夹，转码后存放 m3u8 与 ts 分片）
     */
    public static final String FILE_FOLDER_VIDEO = FILE_FOLDER + "video/";

    /**
     * 分片合并后的视频文件名（转码完成后删除）
     */
    public static final String VIDEO_TEMP_FILE = "temp.mp4";

    /**
     * HEVC 转 mp4 后的视频文件名（转码完成后删除）
     */
    public static final String VIDEO_HEVC2MP4_FILE = "hevc2mp4.mp4";

    /**
     * 合并分片时的读取缓冲区大小（字节）
     */
    public static final int FILE_READ_BUFFER_SIZE = 1024 * 1024;

    /**
     * 视频ID长度、分P ID长度
     */
    public static final int VIDEO_ID_LENGTH = 10;
    public static final int PART_ID_LENGTH = 20;

    /**
     * 服务名称
     * */
    public static final String SERVER_NAME_ADMIN = "easylive-cloud-admin";
    public static final String SERVER_NAME_RESOURCE = "easylive-cloud-resource";
    public static final String SERVER_NAME_WEB = "easylive-cloud-web";
    public static final String SERVER_NAME_INTERACT = "easylive-cloud-interact";
}

