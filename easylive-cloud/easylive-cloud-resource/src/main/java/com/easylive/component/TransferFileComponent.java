package com.easylive.component;

import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UploadFileDto;
import com.easylive.entity.enums.TransferResultEnum;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.utils.FFmpegUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Collections;

/**
 * 视频文件处理：分片合并、转 HLS、回写转码结果
 */
@Slf4j
@Component
public class TransferFileComponent {

    @Resource
    private AppConfig appConfig;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private FFmpegUtils ffmpegUtils;

    @Resource
    private VideoClient videoClient;

    /**
     * 处理一个待转码分P
     *
     * @param updateFilePost 待转码分P（来自转码队列）
     * @return true 抓到了可处理的任务；false 没有可处理的任务（分片未上传完成，已塞回队列）
     */
    public boolean transferVideoPart(VideoPartInfoPost updateFilePost) {
        // 1. 上传信息不存在或分片没有全部上传完成：塞回队列，让出线程去处理下一个任务
        UploadFileDto uploadFileDto = redisComponent.getUploadFileInfo(updateFilePost.getUserId(), updateFilePost.getUploadId());
        int uploadedChunks = (uploadFileDto == null || uploadFileDto.getUploadedChunks() == null) ? 0 : uploadFileDto.getUploadedChunks().size();
        Integer chunks = uploadFileDto == null ? null : uploadFileDto.getChunks();
        if (uploadFileDto == null || chunks == null || uploadedChunks < chunks) {
            redisComponent.addVideoPart2TransferQueue(Collections.singletonList(updateFilePost));
            return false;
        }
        // 文件总大小在此不校验：这里无法提醒用户，前端需按管理后台的系统设置提示（uploadChunk 已按分片累计大小拦截）
        VideoPartInfoPost updatePartPost = new VideoPartInfoPost();
        updatePartPost.setPartId(updateFilePost.getPartId());
        updatePartPost.setVideoId(updateFilePost.getVideoId());
        updatePartPost.setUserId(updateFilePost.getUserId());
        updatePartPost.setUploadId(updateFilePost.getUploadId());
        try {
            // 2. 分片目录搬到正式目录：file/temp/YYYYMMDD/用户id+上传id → file/video/YYYYMMDD/用户id+上传id
            String tempFolderPath = uploadFileDto.getFilePath();
            // 去掉 file/temp 后以 / 开头，即 /YYYYMMDD/用户id+上传id
            String subPath = tempFolderPath.substring(Constants.FILE_FOLDER_TEMP.length() - 1);
            String partFolderPath = Constants.FILE_FOLDER_VIDEO + subPath.substring(1);
            File tempFolder = new File(appConfig.getProjectFolder() + tempFolderPath);
            File partFolder = new File(appConfig.getProjectFolder() + partFolderPath);
            if (!partFolder.exists()) {
                partFolder.mkdirs();
            }
            FileSystemUtils.copyRecursively(tempFolder, partFolder);
            // 3. 删除原先的临时目录
            FileSystemUtils.deleteRecursively(tempFolder);
            // 4. 分片合并为同目录的 temp.mp4（分块读取，避免大文件全部读进内存），合并完删除所有分片
            File videoFile = new File(partFolder, Constants.VIDEO_TEMP_FILE);
            if (videoFile.exists()) {
                videoFile.delete();
            }
            try (FileOutputStream out = new FileOutputStream(videoFile)) {
                byte[] buffer = new byte[Constants.FILE_READ_BUFFER_SIZE];
                for (int i = 1; i <= uploadFileDto.getChunks(); i++) {
                    File chunkFile = new File(partFolder, String.valueOf(i));
                    try (FileInputStream in = new FileInputStream(chunkFile)) {
                        int len;
                        while ((len = in.read(buffer)) != -1) {
                            out.write(buffer, 0, len);
                        }
                    }
                }
            } finally {
                // 分片已合并进 temp.mp4，无论合并是否成功都删除分片
                for (int i = 1; i <= uploadFileDto.getChunks(); i++) {
                    new File(partFolder, String.valueOf(i)).delete();
                }
            }
            // 5. 合并后的视频信息（转码成功后写入，失败时保持为空）
            long fileSize = videoFile.length();
            Integer duration = ffmpegUtils.getVideoInfoDuration(videoFile.getPath());
            // 6. 转 HLS：HEVC 先转 mp4，再转 ts + m3u8，最后删除视频文件
            String videoAbsolutePath = videoFile.getPath();
            if ("hevc".equalsIgnoreCase(ffmpegUtils.getVideoCodec(videoAbsolutePath))) {
                File mp4File = new File(partFolder, Constants.VIDEO_HEVC2MP4_FILE);
                ffmpegUtils.convertHevc2Mp4(videoAbsolutePath, mp4File.getPath());
                videoAbsolutePath = mp4File.getPath();
            }
            ffmpegUtils.convertVideo2Ts(partFolder, videoAbsolutePath);
            new File(videoAbsolutePath).delete();
            videoFile.delete();
            // 7. 转码结果：文件路径指向 m3u8（播放用），大小取合并后的视频大小
            updatePartPost.setFilePath(partFolderPath + "/" + Constants.M3U8);
            updatePartPost.setFileSize(fileSize);
            updatePartPost.setDuration(duration);
            updatePartPost.setTransferResult(TransferResultEnum.SUCCESS.getTransferResult());
        } catch (Exception e) {
            log.error("分P转码失败，partId:{},videoId:{}", updateFilePost.getPartId(), updateFilePost.getVideoId(), e);
            updatePartPost.setTransferResult(TransferResultEnum.FAIL.getTransferResult());
        } finally {
            // 回写数据库：分P转码结果 + 视频整体转码状态
            videoClient.transferVideoPart4Db(updateFilePost.getVideoId(), updateFilePost.getUploadId(),
                    updateFilePost.getUserId(), updatePartPost);
        }
        return true;
    }
}

