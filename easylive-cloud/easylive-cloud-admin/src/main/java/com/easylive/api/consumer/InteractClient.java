package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * admin 调用 interact 的内部接口（user_message 表归属 interact，admin 不直写）
 */
@FeignClient(name = Constants.SERVER_NAME_INTERACT)
public interface InteractClient {

    /**
     * 发送用户消息：管理员没有用户ID，不传发送人（系统消息）
     *
     * @param videoId        关联的视频ID
     * @param messageType    消息类型（MessageTypeEnum）
     * @param replyCommentId 被回复的评论ID（评论消息时用）
     * @param content        评论内容（评论消息时用）
     * @param reason         审核失败原因（系统消息时用）
     */
    @PostMapping(Constants.PATH_INNER + "/userMessage/sendUserMessage")
    void sendUserMessage(@RequestParam("videoId") String videoId, @RequestParam("messageType") Integer messageType,
                         @RequestParam(value = "replyCommentId", required = false) Integer replyCommentId,
                         @RequestParam(value = "content", required = false) String content,
                         @RequestParam(value = "reason", required = false) String reason);
}

