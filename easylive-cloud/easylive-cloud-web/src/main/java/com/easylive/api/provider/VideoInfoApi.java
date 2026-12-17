package com.easylive.api.provider;


import com.easylive.controller.ABaseController;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.enums.TransferResultEnum;
import com.easylive.entity.enums.VideoStatusEnum;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.query.VideoPartInfoPostQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoInfoService;
import com.easylive.service.VideoPartInfoPostService;
import com.easylive.service.VideoPartInfoService;
import org.springframework.transaction.annotation.Transactional;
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
public class VideoInfoApi extends ABaseController {

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private VideoPartInfoPostService videoPartInfoPostService;

    @Resource
    private VideoPartInfoService videoPartInfoService;

    /**
     * 一个分P转码完成后的处理（resource 转码线程回调）
     * uploadId、userId 与调用方签名保持一致，定位分P用 partId
     */
    @PostMapping("/transferVideoPart4Db")
    @Transactional(rollbackFor = Exception.class)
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

    /**
     * 查询待审核的视频（admin 审核列表调用，无参数：状态固定为待审核）
     * 结果中带每个视频的分P信息（videoPartInfoPostList），由 VideoInfoPostMapper 联合查询完成
     */
    @PostMapping("/getPendingVideoInfoList")
    public PaginationResultVO<VideoInfoPost> getPendingVideoInfoList() {
        VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
        videoInfoPostQuery.setStatus(VideoStatusEnum.PENDING_AUDIT.getStatus());
        videoInfoPostQuery.setOrderBy("v.last_update_time desc");
        // 列表要展示分P
        videoInfoPostQuery.setQueryVideoPartInfo(true);
        return videoInfoPostService.findListByPage(videoInfoPostQuery);
    }

    /**
     * 审核视频（admin 审核列表调用）：status 3 审核成功、4 审核失败，reason 为审核失败原因
     * 业务异常由 AGlobalExceptionHandlerController 转成 status=error 的 ResponseVO 返回，
     * admin 侧据此把失败原因抛给前端
     */
    @PostMapping("/auditVideoStatus")
    public ResponseVO auditVideoStatus(@RequestParam String videoId, @RequestParam Integer status,
                                       @RequestParam(required = false) String reason) {
        videoInfoService.auditVideoStatus(videoId, status, reason);
        return getSuccessResponseVO(null);
    }

    /**
     * 根据视频ID获取视频稿件信息（interact 发送消息时调用：取 up 主ID、审核状态）
     * 稿件表一定有该视频（审核失败的视频正式表还没有数据），所以按稿件表查询
     */
    @PostMapping("/getVideoInfoPostByVideoId")
    public VideoInfoPost getVideoInfoPostByVideoId(@RequestParam String videoId) {
        return videoInfoPostService.getVideoInfoPostByVideoId(videoId);
    }

    /**
     * 根据分P ID获取分P信息（resource 播放视频时调用）
     * 先查正式表，正式表没有（视频还没审核通过）再查上传表
     */
    @PostMapping("/getVideoPartInfoByPartId")
    public VideoPartInfo getVideoPartInfoByPartId(@RequestParam String partId) {
        VideoPartInfo videoPartInfo = videoPartInfoService.getVideoPartInfoByPartId(partId);
        if (videoPartInfo != null) {
            return videoPartInfo;
        }
        VideoPartInfoPost videoPartInfoPost = videoPartInfoPostService.getVideoPartInfoPostByPartId(partId);
        if (videoPartInfoPost == null) {
            return null;
        }
        // 正式表还没有该分P：把上传表的信息转成正式表对象返回（播放只需要这些字段）
        VideoPartInfo result = new VideoPartInfo();
        result.setPartId(videoPartInfoPost.getPartId());
        result.setVideoId(videoPartInfoPost.getVideoId());
        result.setUserId(videoPartInfoPost.getUserId());
        result.setPartName(videoPartInfoPost.getPartName());
        result.setPartIndex(videoPartInfoPost.getPartIndex());
        result.setFilePath(videoPartInfoPost.getFilePath());
        result.setFileSize(videoPartInfoPost.getFileSize());
        result.setDuration(videoPartInfoPost.getDuration());
        return result;
    }

    /**
     * 根据分P ID查询所属视频信息（interact 发弹幕/加载弹幕时调用：检查视频是否存在、是否允许发弹幕）
     * 分P ID 先定位到视频ID，再查正式表（弹幕只针对已发布的视频，正式表没有该视频时返回 null）
     */
    @PostMapping("/getVideoInfoByPartId")
    public VideoInfo getVideoInfoByPartId(@RequestParam String partId) {
        VideoPartInfo videoPartInfo = videoPartInfoService.getVideoPartInfoByPartId(partId);
        if (videoPartInfo == null) {
            return null;
        }
        return videoInfoService.getVideoInfoByVideoId(videoPartInfo.getVideoId());
    }

    /**
     * 根据视频ID查询视频信息（interact 发评论、发弹幕时调用，只查正式表）
     */
    @PostMapping("/getVideoInfoByVideoId")
    public VideoInfo getVideoInfoByVideoId(@RequestParam String videoId) {
        return videoInfoService.getVideoInfoByVideoId(videoId);
    }

    /**
     * 视频弹幕数变化（interact 弹幕入库/删除后调用，数据库内 x=x+n，count 为变化数量）
     */
    @PostMapping("/updateBulletCommentCount")
    public void updateBulletCommentCount(@RequestParam String videoId, @RequestParam Integer count) {
        videoInfoService.updateBulletCommentCount(videoId, count);
    }

    /**
     * 视频评论数变化（interact 一级评论入库/删除后调用，数据库内 x=x+n，count 为变化数量）
     */
    @PostMapping("/updateCommentCount")
    public void updateCommentCount(@RequestParam String videoId, @RequestParam Integer count) {
        videoInfoService.updateCommentCount(videoId, count);
    }

    /**
     * 视频点赞数变化（interact 点赞/取消点赞后调用，数据库内 x=x+n，count 为变化数量）
     */
    @PostMapping("/updateLikeCount")
    public void updateLikeCount(@RequestParam String videoId, @RequestParam Integer count) {
        videoInfoService.updateLikeCount(videoId, count);
    }

    /**
     * 视频收藏数变化（interact 收藏/取消收藏后调用，数据库内 x=x+n，count 为变化数量）
     */
    @PostMapping("/updateCollectCount")
    public void updateCollectCount(@RequestParam String videoId, @RequestParam Integer count) {
        videoInfoService.updateCollectCount(videoId, count);
    }

    /**
     * 视频投币数变化（interact 投币后调用，数据库内 x=x+n，count 为变化数量）
     */
    @PostMapping("/updateCoinCount")
    public void updateCoinCount(@RequestParam String videoId, @RequestParam Integer count) {
        videoInfoService.updateCoinCount(videoId, count);
    }
}

