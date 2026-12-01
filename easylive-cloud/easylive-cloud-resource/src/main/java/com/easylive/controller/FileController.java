package com.easylive.controller;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UploadFileDto;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.DateUtil;
import com.easylive.utils.FFmpegUtils;
import com.easylive.utils.StringTools;
import org.springframework.util.FileSystemUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;

@RestController
@Validated
public class FileController extends ABaseController {

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private AppConfig appConfig;

    @Resource
    private FFmpegUtils ffmpegUtils;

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
        // 返回相对文件目录的路径（去掉 FILE_FOLDER 前缀，用户只能访问到文件部分）
        return getSuccessResponseVO(relativePath.substring(Constants.FILE_FOLDER.length()));
    }
}

