package com.easylive.api.provider;


import com.easylive.controller.ABaseController;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.UserMessageService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户消息内部接口（admin 等其它服务调用，user_message 表归属 interact）
 */
@RestController
@RequestMapping(Constants.PATH_INNER + "/userMessage")
@Validated
public class UserMessageApi extends ABaseController {

    @Resource
    private UserMessageService userMessageService;

    /**
     * 发送用户消息
     *
     * @param sendUserId     发送人ID（管理员触发时为空）
     * @param videoId        关联的视频ID
     * @param messageType    消息类型（MessageTypeEnum）
     * @param replyCommentId 被回复的评论ID（评论消息时用）
     * @param content        评论内容（评论消息时用）
     * @param reason         审核失败原因（系统消息时用）
     */
    @PostMapping("/sendUserMessage")
    public ResponseVO sendUserMessage(@RequestParam(value = "sendUserId", required = false) String sendUserId,
                                      @RequestParam("videoId") String videoId,
                                      @RequestParam("messageType") Integer messageType,
                                      @RequestParam(value = "replyCommentId", required = false) Integer replyCommentId,
                                      @RequestParam(value = "content", required = false) String content,
                                      @RequestParam(value = "reason", required = false) String reason) {
        userMessageService.sendUserMessage(sendUserId, videoId, messageType, replyCommentId, content, reason);
        return getSuccessResponseVO(null);
    }

}

