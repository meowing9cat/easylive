package com.easylive.component;

import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.dto.UploadFileDto;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.dto.VideoPlayInfoDto;
import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.entity.po.CategoryInfo;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.redis.RedisUtils;
import com.easylive.utils.DateUtil;
import com.easylive.utils.StringTools;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class RedisComponent {
    @Resource
    private RedisUtils redisUtils;

    @Resource
    private AppConfig appConfig;

    /**
     * 保存验证码：“前缀:验证码token-验证码答案”，有效期5分钟
     *
     * @param checkCode 验证码答案
     * @return 验证码 token
     */
    public String saveCheckCode(String checkCode) {
        String checkCodeToken = UUID.randomUUID().toString().replace("-", "");
        redisUtils.setex(Constants.REDIS_KEY_CHECK_CODE + checkCodeToken, checkCode, 5 * Constants.ONE_MINUTE_MILLISECOND);
        return checkCodeToken;
    }

    /**
     * 根据 token 获取验证码答案
     */
    public String getCheckCode(String checkCodeToken) {
        return (String) redisUtils.get(Constants.REDIS_KEY_CHECK_CODE + checkCodeToken);
    }

    /**
     * 根据 token 删除验证码
     */
    public void deleteCheckCode(String checkCodeToken) {
        redisUtils.delete(Constants.REDIS_KEY_CHECK_CODE + checkCodeToken);
    }

    /**
     * 生成登录 token，保存 token - 用户信息，并回填 token 与失效时间
     *
     * @param userInfoRedisDto 用户信息
     * @return 登录 token
     */
    public String saveTokenUserInfo(UserInfoRedisDto userInfoRedisDto) {
        String token = UUID.randomUUID().toString().replace("-", "");
        userInfoRedisDto.setToken(token);
        userInfoRedisDto.setExpireAt(System.currentTimeMillis() + Constants.LOGIN_TOKEN_EXPIRE);
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_USER_INFO + token, userInfoRedisDto, Constants.LOGIN_TOKEN_EXPIRE);
        return token;
    }

    /**
     * 根据 token 获取登录用户信息
     *
     * @param token 登录 token
     * @return 用户信息，不存在时返回 null
     */
    public UserInfoRedisDto getTokenUserInfo(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return (UserInfoRedisDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_USER_INFO + token);
    }

    /**
     * 生成管理员登录 token，保存 token - 管理员账号
     *
     * @param account 管理员账号
     * @return 登录 token
     */
    public String saveTokenAdminInfo(String account) {
        String token = UUID.randomUUID().toString().replace("-", "");
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_ADMIN_INFO + token, account, Constants.LOGIN_TOKEN_EXPIRE);
        return token;
    }

    /**
     * 根据 token 获取管理员账号
     *
     * @param token 登录 token
     * @return 管理员账号，不存在时返回 null
     */
    public String getTokenAdminInfo(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return (String) redisUtils.get(Constants.REDIS_KEY_TOKEN_ADMIN_INFO + token);
    }

    /**
     * 保存分类缓存：构建二级树结构（二级分类只出现在一级分类的 children 中），不自动过期
     *
     * @param categoryInfoList 数据库中的全部分类
     */
    public void saveCategoryList(List<CategoryInfo> categoryInfoList) {
        List<CategoryInfo> firstLevelList = new ArrayList<>();
        Map<Integer, List<CategoryInfo>> childrenMap = new HashMap<>();
        if (categoryInfoList != null) {
            for (CategoryInfo categoryInfo : categoryInfoList) {
                if (Constants.CATEGORY_TOP_PARENT_ID.equals(categoryInfo.getpCategoryId())) {
                    categoryInfo.setChildren(new ArrayList<>());
                    firstLevelList.add(categoryInfo);
                } else {
                    childrenMap.computeIfAbsent(categoryInfo.getpCategoryId(), k -> new ArrayList<>()).add(categoryInfo);
                }
            }
        }
        for (CategoryInfo firstLevel : firstLevelList) {
            List<CategoryInfo> children = childrenMap.get(firstLevel.getCategoryId());
            if (children != null) {
                children.sort(Comparator.comparing(CategoryInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
                firstLevel.setChildren(children);
            }
        }
        firstLevelList.sort(Comparator.comparing(CategoryInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
        redisUtils.set(Constants.REDIS_KEY_CATEGORY_LIST, firstLevelList);
    }

    /**
     * 获取分类缓存（二级树结构）
     */
    public List<CategoryInfo> getCategoryList() {
        return (List<CategoryInfo>) redisUtils.get(Constants.REDIS_KEY_CATEGORY_LIST);
    }

    /**
     * 获取系统设置，缓存不存在时按默认值创建对象并写入缓存
     */
    public SysSettingDto getSysSetting() {
        SysSettingDto sysSettingDto = (SysSettingDto) redisUtils.get(Constants.REDIS_KEY_SYS_SETTING);
        if (sysSettingDto == null) {
            sysSettingDto = new SysSettingDto();
            saveSysSetting(sysSettingDto);
        }
        return sysSettingDto;
    }

    /**
     * 保存系统设置（不自动过期）
     */
    public void saveSysSetting(SysSettingDto sysSettingDto) {
        redisUtils.set(Constants.REDIS_KEY_SYS_SETTING, sysSettingDto);
    }

    /**
     * 保存分片上传信息：生成上传ID、创建临时目录（项目文件夹/file/temp/YYYYMMDD/用户id+上传id），上传信息保存一天
     *
     * @param userId   上传用户ID
     * @param fileName 原始文件名
     * @param chunks   分片总数
     * @return 上传ID
     */
    public String saveUploadFileInfo(String userId, String fileName, Integer chunks) {
        String uploadId = StringTools.getRandomString(15);
        UploadFileDto uploadFileDto = new UploadFileDto();
        uploadFileDto.setUploadId(uploadId);
        uploadFileDto.setFileName(fileName);
        uploadFileDto.setChunks(chunks);
        // 相对项目文件夹的路径：file/temp/YYYYMMDD/用户id+上传id
        String day = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMMDD.getPattern());
        String filePath = Constants.FILE_FOLDER_TEMP + day + "/" + userId + uploadId;
        uploadFileDto.setFilePath(filePath);
        // 临时目录不存在时创建
        File folder = new File(appConfig.getProjectFolder() + filePath);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        // 上传信息一天后过期（过期后需重新获取上传ID）
        redisUtils.setex(Constants.REDIS_KEY_UPLOAD_FILE_INFO + userId + uploadId, uploadFileDto, Constants.ONE_DAY_MILLISECOND);
        return uploadId;
    }

    /**
     * 获取分片上传信息
     *
     * @param userId   上传用户ID
     * @param uploadId 上传ID
     * @return 上传信息，不存在时返回 null
     */
    public UploadFileDto getUploadFileInfo(String userId, String uploadId) {
        if (StringTools.isEmpty(userId) || StringTools.isEmpty(uploadId)) {
            return null;
        }
        return (UploadFileDto) redisUtils.get(Constants.REDIS_KEY_UPLOAD_FILE_INFO + userId + uploadId);
    }

    /**
     * 删除分片上传信息（取消上传时先删缓存，避免删除临时目录期间还有分片写入）
     *
     * @param userId   上传用户ID
     * @param uploadId 上传ID
     */
    public void delUploadFileInfo(String userId, String uploadId) {
        redisUtils.delete(Constants.REDIS_KEY_UPLOAD_FILE_INFO + userId + uploadId);
    }

    /**
     * 待转码分P追加到转码队列（全局队列，不自动过期）
     *
     * @param videoPartInfoPostList 待转码分P列表
     */
    public void addVideoPart2TransferQueue(List<VideoPartInfoPost> videoPartInfoPostList) {
        redisUtils.lpushAll(Constants.REDIS_KEY_VIDEO_PART_TRANSFER_QUEUE, videoPartInfoPostList, 0);
    }

    /**
     * 待删除分P追加到删除队列（按视频ID区分队列，7天过期）
     *
     * @param videoId      视频ID
     * @param partPathList 分P文件相对项目文件夹的路径列表
     */
    public void addVideoPart2DelQueue(String videoId, List<String> partPathList) {
        redisUtils.lpushAll(Constants.REDIS_KEY_VIDEO_PART_DEL_QUEUE + videoId, partPathList, Constants.ONE_WEEK_MILLISECOND);
    }

    /**
     * 获取视频的待删分P路径列表
     *
     * @param videoId 视频ID
     * @return 分P文件相对项目文件夹的路径列表，不存在时返回空列表
     */
    public List<String> getDelPartList(String videoId) {
        List<String> partPathList = (List<String>) redisUtils.getQueueList(Constants.REDIS_KEY_VIDEO_PART_DEL_QUEUE + videoId);
        return partPathList == null ? new ArrayList<>() : partPathList;
    }

    /**
     * 清理视频的待删分P记录
     *
     * @param videoId 视频ID
     */
    public void cleanDelPartList(String videoId) {
        redisUtils.delete(Constants.REDIS_KEY_VIDEO_PART_DEL_QUEUE + videoId);
    }

    /**
     * 播放信息加入播放处理队列（全局队列，不自动过期）
     *
     * @param videoPlayInfoDto 播放信息
     */
    public void addVideoPlay2Queue(VideoPlayInfoDto videoPlayInfoDto) {
        redisUtils.lpush(Constants.REDIS_KEY_VIDEO_PLAY_QUEUE, videoPlayInfoDto, 0L);
    }

    /**
     * 从播放处理队列取出一条播放信息（rpop，同一任务只会被一个线程拿到）
     *
     * @return 播放信息，队列为空时返回 null
     */
    public VideoPlayInfoDto getVideoPlayFromQueue() {
        return (VideoPlayInfoDto) redisUtils.rpop(Constants.REDIS_KEY_VIDEO_PLAY_QUEUE);
    }

    /**
     * 根据分P ID 取分P信息缓存
     *
     * @param partId 分P ID
     * @return 分P信息，缓存不存在时返回 null
     */
    public VideoPartInfo getVideoPartInfo(String partId) {
        if (StringTools.isEmpty(partId)) {
            return null;
        }
        return (VideoPartInfo) redisUtils.get(Constants.REDIS_KEY_VIDEO_PART_INFO + partId);
    }

    /**
     * 缓存分P信息（播放时避免每次都远程查询）
     *
     * @param videoPartInfo 分P信息
     */
    public void saveVideoPartInfo(VideoPartInfo videoPartInfo) {
        if (videoPartInfo == null || StringTools.isEmpty(videoPartInfo.getPartId())) {
            return;
        }
        redisUtils.setex(Constants.REDIS_KEY_VIDEO_PART_INFO + videoPartInfo.getPartId(),
                videoPartInfo, Constants.VIDEO_PART_INFO_EXPIRE);
    }

    /**
     * 分片上传信息更新脚本（原子执行）：
     * 1、uploadedChunks 中已经存在当前分片编号时返回 0，不重复累加文件大小；
     * 2、否则把分片编号追加到 uploadedChunks 末尾，并累加文件大小，返回 1；
     * 3、上传信息不存在返回 -1，数据格式异常返回 -2。
     * 注意：redis 中保存的是序列化后的 json 字符串，集合字段可能带类型信息（形如 ["java.util.ArrayList",[1,2]]），
     * 脚本按括号层级定位数组文本，并把原有的类型信息原样保留，避免反序列化时找不到类型。
     */
    private static final String LUA_UPDATE_UPLOAD_FILE_INFO =
            "local key = KEYS[1]\n" +
                    "local chunkNo = tostring(ARGV[1]):gsub('\"', '')\n" +
                    "local sizeStr = tostring(ARGV[2]):gsub('\"', '')\n" +
                    "local size = tonumber(sizeStr)\n" +
                    "if size == nil or tonumber(chunkNo) == nil then\n" +
                    "    return -2\n" +
                    "end\n" +
                    "local json = redis.call('GET', key)\n" +
                    "if not json then\n" +
                    "    return -1\n" +
                    "end\n" +
                    "local fieldStart, fieldEnd = string.find(json, '\"uploadedChunks\":', 1, true)\n" +
                    "if not fieldStart then\n" +
                    "    return -2\n" +
                    "end\n" +
                    "local arrayStart = fieldEnd + 1\n" +
                    "while arrayStart <= string.len(json) and string.sub(json, arrayStart, arrayStart) == ' ' do\n" +
                    "    arrayStart = arrayStart + 1\n" +
                    "end\n" +
                    "if string.sub(json, arrayStart, arrayStart) ~= '[' then\n" +
                    "    return -2\n" +
                    "end\n" +
                    "local depth = 0\n" +
                    "local arrayEnd = arrayStart\n" +
                    "while arrayEnd <= string.len(json) do\n" +
                    "    local c = string.sub(json, arrayEnd, arrayEnd)\n" +
                    "    if c == '[' then\n" +
                    "        depth = depth + 1\n" +
                    "    elseif c == ']' then\n" +
                    "        depth = depth - 1\n" +
                    "        if depth == 0 then\n" +
                    "            break\n" +
                    "        end\n" +
                    "    end\n" +
                    "    arrayEnd = arrayEnd + 1\n" +
                    "end\n" +
                    "if depth ~= 0 then\n" +
                    "    return -2\n" +
                    "end\n" +
                    "local arrayText = string.sub(json, arrayStart, arrayEnd)\n" +
                    "local chunks = {}\n" +
                    "for num in string.gmatch(arrayText, '%d+') do\n" +
                    "    if tonumber(num) == tonumber(chunkNo) then\n" +
                    "        return 0\n" +
                    "    end\n" +
                    "    chunks[#chunks + 1] = num\n" +
                    "end\n" +
                    "chunks[#chunks + 1] = chunkNo\n" +
                    "local arrayType = string.match(arrayText, '^%[\"([^\"]+)\"')\n" +
                    "local inner = table.concat(chunks, ',')\n" +
                    "local newArrayText\n" +
                    "if arrayType then\n" +
                    "    newArrayText = '[\"' .. arrayType .. '\",[' .. inner .. ']]'\n" +
                    "else\n" +
                    "    newArrayText = '[' .. inner .. ']'\n" +
                    "end\n" +
                    "json = string.sub(json, 1, arrayStart - 1) .. newArrayText .. string.sub(json, arrayEnd + 1)\n" +
                    "local sizePos, sizeEnd = string.find(json, '\"fileSize\":%d+')\n" +
                    "if not sizePos then\n" +
                    "    return -2\n" +
                    "end\n" +
                    "local fileSize = tonumber(string.match(json, '\"fileSize\":(%d+)')) + size\n" +
                    "json = string.sub(json, 1, sizePos - 1) .. '\"fileSize\":' .. string.format('%.0f', fileSize) .. string.sub(json, sizeEnd + 1)\n" +
                    "redis.call('SET', key, json)\n" +
                    "return 1\n";

    /**
     * 使用 lua 脚本原子更新已上传分片和文件大小
     *
     * @param userId   上传用户ID
     * @param uploadId 上传ID
     * @param chunkNo  分片编号
     * @param size     当前分片大小（字节）
     * @return 1 更新成功；0 分片已上传过，未做更新；-1 上传信息不存在；-2 数据异常
     */
    public Long updateUploadFileInfo(String userId, String uploadId, Integer chunkNo, Long size) {
        String key = Constants.REDIS_KEY_UPLOAD_FILE_INFO + userId + uploadId;
        // 参数统一转成字符串传入，脚本内会去掉序列化可能带上的引号，避免不同参数序列化方式的影响
        return redisUtils.executeLua(LUA_UPDATE_UPLOAD_FILE_INFO, Collections.singletonList(key),
                String.valueOf(chunkNo), String.valueOf(size));
    }

    /**
     * 视频播放心跳：记录设备在该分P下的播放时间戳（在线人数统计用），并把分P加入最近播放集合
     *
     * @param partId   分P ID
     * @param deviceId 设备ID
     * @return true 表示 zset 中原来没有该设备，即刚开始播放
     */
    public boolean addVideoPlayCount(String partId, String deviceId) {
        if (StringTools.isEmpty(partId) || StringTools.isEmpty(deviceId)) {
            return false;
        }
        String key = Constants.REDIS_KEY_VIDEO_PLAY_COUNT + partId;
        // member 为设备ID，score 为当前时间戳；zadd 返回 true 表示新加入（之前不在 zset 中）
        boolean newPlay = redisUtils.zadd(key, deviceId, System.currentTimeMillis());
        // 有新播放时更新存活时间（30分钟）
        redisUtils.expire(key, Constants.VIDEO_PLAY_COUNT_EXPIRE);
        // 记录最近被播放过的分P（集合去重）
        redisUtils.sadd(Constants.REDIS_KEY_VIDEO_PLAY_PART_ID_LIST, partId);
        return newPlay;
    }

    /**
     * 获取分P当前的在线设备数量（先把当前设备的播放时间戳更新为当前时间）
     *
     * @param partId   分P ID
     * @param deviceId 设备ID
     * @return 在线设备数量
     */
    public long getVideoPlayCount(String partId, String deviceId) {
        addVideoPlayCount(partId, deviceId);
        return redisUtils.getZSetSize(Constants.REDIS_KEY_VIDEO_PLAY_COUNT + partId);
    }

    /**
     * 获取最近被播放过的分P ID集合（清理在线人数过期设备用）
     *
     * @return 分P ID集合，不存在时返回空集合
     */
    public Set<String> getVideoPlayPartIdList() {
        Set<Object> partIdSet = redisUtils.getSetValues(Constants.REDIS_KEY_VIDEO_PLAY_PART_ID_LIST);
        Set<String> resultSet = new HashSet<>();
        if (partIdSet == null) {
            return resultSet;
        }
        for (Object partId : partIdSet) {
            resultSet.add(String.valueOf(partId));
        }
        return resultSet;
    }

    /**
     * 清理分P在线设备中已过期的设备（最后播放时间早于当前时间-8秒的设备），
     * zset 被清空（key 随之删除）时把该分P从最近播放集合中移除，避免无意义的轮询
     * 注意：若在删除期间恰好有新设备播放，心跳会重新把分P加入集合，不会漏清理
     *
     * @param partId 分P ID
     */
    public void removeExpiredVideoPlayCount(String partId) {
        if (StringTools.isEmpty(partId)) {
            return;
        }
        String key = Constants.REDIS_KEY_VIDEO_PLAY_COUNT + partId;
        long expireTime = System.currentTimeMillis() - Constants.VIDEO_PLAY_DEVICE_EXPIRE;
        redisUtils.zsetRemoveRangeByScore(key, 0, expireTime);
        // zset 中已没有在线设备（redis 中空 zset 会被自动删除）
        if (!redisUtils.keyExists(key)) {
            redisUtils.srem(Constants.REDIS_KEY_VIDEO_PLAY_PART_ID_LIST, partId);
        }
    }

}

