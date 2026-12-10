package com.easylive.controller;

import com.easylive.annotation.RecordUserMessage;
import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;


@RestController
@RequestMapping("/video")
@Validated
public class VideoInfoController extends ABaseController {

    @Resource
    private VideoClient videoClient;

    /**
     * 加载待审核的视频列表（固定查 video_info_post 表 status=2，无参数）
     * 视频数据归属 web 模块，这里通过内部接口获取，分P信息在 videoPartInfoPostList 中
     */
    @PostMapping("/loadPendingVideoList")
    public ResponseVO loadPendingVideoList() {
        PaginationResultVO<VideoInfoPost> result = videoClient.getPendingVideoInfoList();
        return getSuccessResponseVO(result);
    }

    /**
     * 审核视频
     * 视频数据归属 web 模块，状态流转与正式表同步都在 web 的 service 里完成（事务保证）
     * 审核完成后由 UserMessageOperationAspect 给 up 主发送系统消息
     *
     * @param videoId 视频ID
     * @param status  审核状态：3 审核成功、4 审核失败
     * @param reason  审核失败原因（审核失败时用）
     */
    @PostMapping("/auditVideoStatus")
    @RecordUserMessage(messageType = MessageTypeEnum.SYS)
    public ResponseVO auditVideoStatus(@NotEmpty String videoId, @NotNull Integer status, String reason) {
        // web 侧的执行结果：业务异常被转成 status=error 的 ResponseVO，这里再抛出去让前端看到失败原因
        ResponseVO responseVO = videoClient.auditVideoStatus(videoId, status, reason);
        if (responseVO == null || !STATUC_SUCCESS.equals(responseVO.getStatus())) {
            throw new BusinessException(responseVO == null ? "视频审核失败" : responseVO.getInfo());
        }
        return getSuccessResponseVO(null);
    }
}

