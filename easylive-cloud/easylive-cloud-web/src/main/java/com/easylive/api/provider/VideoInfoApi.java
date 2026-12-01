package com.easylive.api.provider;


import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.TransferResultEnum;
import com.easylive.entity.enums.VideoStatusEnum;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.query.VideoPartInfoPostQuery;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoPartInfoPostService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping(Constants.PATH_INNER + "/video")
@Validated
public class VideoInfoApi {

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoPartInfoPostService videoPartInfoPostService;

    /**
     * 一个分P转码完成后的处理（resource 转码线程回调）
     * uploadId、userId 与调用方签名保持一致，定位分P用 partId
     */
    @PostMapping("/transferVideoPart4Db")
    public void transferVideoPart4Db(@RequestParam String videoId, @RequestParam String uploadId, @RequestParam String userId,
                                     @RequestBody VideoPartInfoPost updatePartPost) {
        // 1. 更新当前分P的转码状态（转码成功时同时写入文件路径、文件大小、时长）
        VideoPartInfoPost partUpdateBean = new VideoPartInfoPost();
        partUpdateBean.setFilePath(updatePartPost.getFilePath());
        partUpdateBean.setFileSize(updatePartPost.getFileSize());
        partUpdateBean.setDuration(updatePartPost.getDuration());
        partUpdateBean.setTransferResult(updatePartPost.getTransferResult());
        videoPartInfoPostService.updateVideoPartInfoPostByPartId(partUpdateBean, updatePartPost.getPartId());

        // 2. 查询同视频的分P状态
        VideoPartInfoPostQuery partQuery = new VideoPartInfoPostQuery();
        partQuery.setVideoId(videoId);
        List<VideoPartInfoPost> partList = videoPartInfoPostService.findListByParam(partQuery);

        // 3. 有转码失败的分P：视频置为转码失败，直接结束
        for (VideoPartInfoPost part : partList) {
            if (TransferResultEnum.FAIL == TransferResultEnum.getByTransferResult(part.getTransferResult())) {
                updateVideoInfoPost(videoId, VideoStatusEnum.TRANSFER_FAIL.getStatus(), null);
                return;
            }
        }
        // 4. 还有转码中的分P：说明视频还没转码完成，等其它分P处理完
        for (VideoPartInfoPost part : partList) {
            if (TransferResultEnum.TRANSFERRING == TransferResultEnum.getByTransferResult(part.getTransferResult())) {
                return;
            }
        }
        // 5. 没有转码中的分P：视频转码完成，计算总时长（分P时长相加）并置为待审核
        //    最后一个分P负责收尾，不存在并发问题
        Integer duration = videoPartInfoPostService.findSumDurationByVideoId(videoId);
        updateVideoInfoPost(videoId, VideoStatusEnum.PENDING_AUDIT.getStatus(), duration);
    }

    /**
     * 更新视频上传表状态（duration 为空时不更新）
     */
    private void updateVideoInfoPost(String videoId, Integer status, Integer duration) {
        VideoInfoPost updateBean = new VideoInfoPost();
        updateBean.setStatus(status);
        updateBean.setDuration(duration);
        updateBean.setLastUpdateTime(new Date());
        videoInfoPostService.updateVideoInfoPostByVideoId(updateBean, videoId);
    }
}

