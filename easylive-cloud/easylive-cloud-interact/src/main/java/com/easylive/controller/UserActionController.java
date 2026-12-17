package com.easylive.controller;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.annotation.RecordUserMessage;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.UserActionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;


@RestController
@RequestMapping("/userAction")
@Validated
public class UserActionController extends ABaseController {

    @Resource
    private UserActionService userActionService;

    /**
     * 评论点赞（需要登录，分布式事务）：已点赞则取消点赞，已点踩则取消点踩后再点赞
     *
     * @param commentId 评论ID
     */
    @PostMapping("/doCommentLike")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO doCommentLike(@NotNull Integer commentId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        userActionService.doCommentLike(userInfoRedisDto.getUserId(), commentId);
        return getSuccessResponseVO(null);
    }

    /**
     * 评论点踩（需要登录，分布式事务）：已点踩则取消点踩，已点赞则取消点赞后再点踩
     * （消息类型里没有点踩，点踩不发消息）
     *
     * @param commentId 评论ID
     */
    @PostMapping("/doCommentHate")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO doCommentHate(@NotNull Integer commentId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        userActionService.doCommentHate(userInfoRedisDto.getUserId(), commentId);
        return getSuccessResponseVO(null);
    }

    /**
     * 视频点赞（需要登录，分布式事务）：已点赞则取消点赞
     *
     * @param videoId 视频ID
     */
    @PostMapping("/doVideoLike")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(messageType = MessageTypeEnum.LIKE)
    public ResponseVO doVideoLike(@NotEmpty String videoId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        userActionService.doVideoLike(userInfoRedisDto.getUserId(), videoId);
        return getSuccessResponseVO(null);
    }

    /**
     * 视频收藏（需要登录，分布式事务）：已收藏则取消收藏
     *
     * @param videoId 视频ID
     */
    @PostMapping("/doVideoCollect")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(messageType = MessageTypeEnum.COLLECTION)
    public ResponseVO doVideoCollect(@NotEmpty String videoId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        userActionService.doVideoCollect(userInfoRedisDto.getUserId(), videoId);
        return getSuccessResponseVO(null);
    }

    /**
     * 视频投币（需要登录，分布式事务）：投币不能重复，硬币不足报错
     *
     * @param videoId     视频ID
     * @param actionCount 投币数量（1~2）
     */
    @PostMapping("/doVideoCoin")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(messageType = MessageTypeEnum.COIN)
    public ResponseVO doVideoCoin(@NotEmpty String videoId, @NotNull Integer actionCount) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        userActionService.doVideoCoin(userInfoRedisDto.getUserId(), videoId, actionCount);
        return getSuccessResponseVO(null);
    }
}

