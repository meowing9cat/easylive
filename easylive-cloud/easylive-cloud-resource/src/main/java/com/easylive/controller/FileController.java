package com.easylive.controller;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.api.consumer.VideoClient;
import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UploadFileDto;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.dto.VideoPlayInfoDto;
import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.entity.enums.FileTypeEnum;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.DateUtil;
import com.easylive.utils.FFmpegUtils;
import com.easylive.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.FileSystemUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;

@Slf4j
@RestController
@Validated
public class FileController extends ABaseController {

    /**
     * 图片文件的浏览器缓存时间（秒），30天
     */
    private static final long IMAGE_CACHE_SECONDS = 30 * 24 * 60 * 60;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private AppConfig appConfig;

    @Resource
    private FFmpegUtils ffmpegUtils;

    @Resource
    private VideoClient videoClient;

    /**
     * 获取文件分片上传ID，并创建临时上传目录
     *
     * @param fileName 原始文件名
     * @param chunks   文件分片数量
     */
    @PostMapping("/getUploadId")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO getUploadId(@NotEmpty String fileName, @NotNull @Min(1) Integer chunks) {
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        String uploadId = redisComponent.saveUploadFileInfo(userInfoRedisDto.getUserId(), fileName, chunks);
        return getSuccessResponseVO(uploadId);
    }

    /**
     * 上传文件分片
     *
     * @param chunkFile 分片文件
     * @param chunkNo   当前分片编号（从 1 开始）
     * @param uploadId  上传ID
     */
    @PostMapping("/uploadChunk")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO uploadChunk(MultipartFile chunkFile, @NotNull @Min(1) Integer chunkNo, @NotEmpty String uploadId) throws IOException {
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        String userId = userInfoRedisDto.getUserId();
        // key 中包含用户id，读取不到即上传信息已失效或不属于当前用户
        UploadFileDto uploadFileDto = redisComponent.getUploadFileInfo(userId, uploadId);
        if (uploadFileDto == null) {
            throw new BusinessException("上传信息不存在，请重新上传");
        }
        if (chunkNo > uploadFileDto.getChunks()) {
            throw new BusinessException("分片编号不正确");
        }
        if (chunkFile == null || chunkFile.isEmpty()) {
            throw new BusinessException("上传分片不能为空");
        }
        // 单个分片大小限制（配置项 upload.chunk.size，单位MB）
        long chunkSizeLimit = appConfig.getUploadChunkSize() * Constants.ONE_MB;
        if (chunkFile.getSize() > chunkSizeLimit) {
            throw new BusinessException("分片大小超过限制");
        }
        // 整个文件大小限制（系统设置，单位MB）；并发上传时可能略微超出，合并时会再校验一次
        long fileSizeLimit = redisComponent.getSysSetting().getVideoSize() * Constants.ONE_MB;
        long uploadedSize = uploadFileDto.getFileSize() == null ? 0L : uploadFileDto.getFileSize();
        if (uploadedSize + chunkFile.getSize() > fileSizeLimit) {
            throw new BusinessException("文件大小超过限制");
        }
        File folder = new File(appConfig.getProjectFolder() + uploadFileDto.getFilePath());
        if (!folder.exists()) {
            folder.mkdirs();
        }
        // 先以随机名称保存分片，再原子重命名为分片编号（无需文件后缀名）
        File tempFile = new File(folder, StringTools.getRandomString(15));
        chunkFile.transferTo(tempFile);
        File chunkFileDest = new File(folder, String.valueOf(chunkNo));
        try {
            Files.move(tempFile.toPath(), chunkFileDest.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.move(tempFile.toPath(), chunkFileDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        // lua 原子登记分片：已存在时返回0（不重复累加文件大小）
        Long result = redisComponent.updateUploadFileInfo(userId, uploadId, chunkNo, chunkFile.getSize());
        if (result == null || result < 0) {
            throw new BusinessException("上传信息已失效，请重新上传");
        }
        return getSuccessResponseVO(null);
    }

    /**
     * 取消分片上传：校验上传信息存在后，先删除缓存（防止删除目录期间还有分片写入），再删除上传临时目录及内部所有文件
     *
     * @param uploadId 上传ID
     */
    @PostMapping("/delUploadVideoPart")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delUploadVideoPart(@NotEmpty String uploadId) {
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        String userId = userInfoRedisDto.getUserId();
        // key 中包含用户id，读取不到即上传信息已失效或不属于当前用户
        UploadFileDto uploadFileDto = redisComponent.getUploadFileInfo(userId, uploadId);
        if (uploadFileDto == null) {
            throw new BusinessException("上传信息不存在");
        }
        // 先删缓存：缓存失效后，后续再上传分片会提示重新上传，不会再往待删除的目录里写
        redisComponent.delUploadFileInfo(userId, uploadId);
        // 删除上传临时目录及内部所有文件（删除失败不影响接口返回，目录为临时目录）
        File folder = new File(appConfig.getProjectFolder() + uploadFileDto.getFilePath());
        if (folder.exists()) {
            FileSystemUtils.deleteRecursively(folder);
        }
        return getSuccessResponseVO(null);
    }

    /**
     * 上传图片（封面等）：保存到 项目文件夹/file/cover/YYYYMMDD/，文件名称为30位随机串+原后缀
     *
     * @param file            图片文件
     * @param createThumbnail 是否需要创建缩略图（与原文件同目录，文件名+Constants.IMAGE_THUMBNAIL_SUFFIX）
     */
    @PostMapping("/uploadImage")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO uploadImage(MultipartFile file, Boolean createThumbnail) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("图片文件不能为空");
        }
        String suffix = "";
        String originalFileName = file.getOriginalFilename();
        if (!StringTools.isEmpty(originalFileName) && originalFileName.lastIndexOf(".") > 0) {
            suffix = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        String day = DateUtil.format(new Date(), DateTimePatternEnum.YYYYMMDD.getPattern());
        // 相对项目文件夹的路径：file/cover/YYYYMMDD/30位随机串+后缀（只在这里拼一次，避免路径写死）
        String relativePath = Constants.FILE_FOLDER_COVER + day + "/" + StringTools.getRandomString(30) + suffix;
        File destFile = new File(appConfig.getProjectFolder() + relativePath);
        File folder = destFile.getParentFile();
        if (!folder.exists()) {
            folder.mkdirs();
        }
        file.transferTo(destFile);
        // 生成缩略图：在原文件夹生成 原文件名+后缀 的缩略图文件
        if (Boolean.TRUE.equals(createThumbnail)) {
            ffmpegUtils.createImageThumbnail(destFile.getPath());
        }
        // 返回相对文件目录的路径
        return getSuccessResponseVO(relativePath);
    }

    /**
     * 读取文件并写入响应（路径为相对项目文件夹的路径）
     *
     * @param response 响应
     * @param filePath 相对项目文件夹的路径
     */
    protected void readFile(HttpServletResponse response, String filePath) {
        // 相对路径拼接为完整路径
        File file = new File(appConfig.getProjectFolder() + filePath);
        // 文件不存在就不写了
        if (!file.exists()) {
            return;
        }
        try (FileInputStream fileInputStream = new FileInputStream(file);
             OutputStream outputStream = response.getOutputStream()) {
            // 以字节数组为缓冲区循环写文件
            byte[] buffer = new byte[Constants.FILE_READ_BUFFER_SIZE];
            int len;
            while ((len = fileInputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();
        } catch (Exception e) {
            log.error("读取文件失败，filePath:{}", filePath, e);
        }
    }

    /**
     * 获取资源文件（图片等静态资源）
     *
     * @param sourceName 相对项目文件夹的路径
     */
    @GetMapping("/getResource")
    public void getResource(HttpServletResponse response, @NotEmpty String sourceName) {
        // 路径合法性校验：不允许 ../ 之类的成分跳出项目文件夹
        StringTools.checkPathLegal(sourceName);
        // 后缀决定文件类型，类型不认识的一律不返回
        String suffix = getFileSuffix(sourceName);
        FileTypeEnum fileTypeEnum = FileTypeEnum.getBySuffix(suffix);
        if (fileTypeEnum == null) {
            throw new BusinessException("文件类型不支持");
        }
        // 图片：浏览器缓存30天，后缀即图片类型（.png → image/png）
        if (FileTypeEnum.IMAGE == fileTypeEnum) {
            response.setHeader("Cache-Control", "max-age=" + IMAGE_CACHE_SECONDS);
            response.setContentType("image/" + suffix.substring(1));
        }
        readFile(response, sourceName);
    }

    /**
     * 获取视频分P的m3u8文件，并把播放信息写入播放处理队列
     * 还没过审核的分P，网页用户是拿不到分P ID的，文件存储位置也不对外暴露
     *
     * @param partId 分P ID
     */
    @GetMapping("/videoResource/{partId}")
    public void getVideoResource(HttpServletRequest request, HttpServletResponse response, @PathVariable String partId) {
        // 1. 获取分P信息（优先取 redis 缓存，缓存没有时远程查询；播放失败时抛异常）
        VideoPartInfo videoPartInfo = getVideoPartInfoWithCache(partId);
        // 2. file_path 存的就是分P文件夹，m3u8 固定为分P文件夹下的 Constants.M3U8 文件
        String m3u8Path = videoPartInfo.getFilePath() + "/" + Constants.M3U8;
        response.setContentType("application/vnd.apple.mpegurl");
        response.setHeader("Cache-Control", "public, max-age=3600");
        readFile(response, m3u8Path);

        // 3. 播放信息入队列（播放量、播放历史由 web 的队列任务处理；未登录时userId为空）
        VideoPlayInfoDto videoPlayInfoDto = new VideoPlayInfoDto();
        videoPlayInfoDto.setVideoId(videoPartInfo.getVideoId());
        videoPlayInfoDto.setPartIndex(videoPartInfo.getPartIndex());
        videoPlayInfoDto.setUserId(getUserIdFromCookie(request));
        redisComponent.addVideoPlay2Queue(videoPlayInfoDto);
    }

    /**
     * 获取视频分P的 ts 分片文件（与 m3u8 在同一个分P文件夹，文件名为 ts 参数）
     *
     * @param partId 分P ID（与 m3u8 用同一个ID，便于前端拼接相对地址）
     * @param ts     ts 文件名
     */
    @GetMapping("/videoResource/{partId}/{ts:.+}")
    public void getVideoResourceTs(HttpServletResponse response, @PathVariable String partId, @PathVariable String ts) {
        // ts 只是分P文件夹下的文件名，同样要校验路径合法性
        StringTools.checkPathLegal(ts);
        // 分P信息优先取缓存，避免每个 ts 分片都远程查询一次
        VideoPartInfo videoPartInfo = getVideoPartInfoWithCache(partId);
        // file_path 是分P文件夹，ts 与 m3u8 在同一层
        String filePath = videoPartInfo.getFilePath() + "/" + ts;
        response.setContentType("video/mp2t");
        response.setHeader("Cache-Control", "public, max-age=3600");
        readFile(response, filePath);
    }

    /**
     * 获取分P信息：优先取 redis 缓存，缓存没有时远程查询后写入缓存
     * 只缓存 filePath 有值的分P，避免转码中的分P被缓存后一直取不到文件
     *
     * @param partId 分P ID
     */
    private VideoPartInfo getVideoPartInfoWithCache(String partId) {
        // 1. 先查缓存
        VideoPartInfo videoPartInfo = redisComponent.getVideoPartInfo(partId);
        if (videoPartInfo != null) {
            return videoPartInfo;
        }
        // 2. 缓存没有时远程查询（正式表没有时从上传表取）
        videoPartInfo = videoClient.getVideoPartInfoByPartId(partId);
        if (videoPartInfo == null || StringTools.isEmpty(videoPartInfo.getFilePath())) {
            throw new BusinessException("视频文件不存在");
        }
        // 3. 写入缓存，后续请求（含 ts 分片）不再远程调用
        redisComponent.saveVideoPartInfo(videoPartInfo);
        return videoPartInfo;
    }

    /**
     * 取文件后缀（带点，小写）
     */
    private String getFileSuffix(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") < 0) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
    }

    /**
     * 从 Cookie 中的登录 token 获取用户ID（未登录返回 null）
     */
    private String getUserIdFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (Constants.TOKEN_WEB.equals(cookie.getName())) {
                UserInfoRedisDto userInfoRedisDto = redisComponent.getTokenUserInfo(cookie.getValue());
                return userInfoRedisDto == null ? null : userInfoRedisDto.getUserId();
            }
        }
        return null;
    }
}

