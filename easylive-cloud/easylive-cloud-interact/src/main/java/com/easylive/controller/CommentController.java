package com.easylive.controller;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.annotation.RecordUserMessage;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoCommentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;


@RestController
@RequestMapping("/comment")
@Validated
public class CommentController extends ABaseController {

    @Resource
    private VideoCommentService videoCommentService;

    /**
     * 发送评论（需要登录，分布式事务，成功后注解发送消息）
     * replyCommentId 为空是一级评论，否则是回复某条评论
     *
     * @param videoId        视频ID
     * @param replyCommentId 被回复的评论ID（一级评论不传）
     * @param content        评论内容
     * @param imgPath        评论图片路径（多张用逗号分隔，相对项目文件夹的路径，无图片不传）
     */
    @PostMapping("/postComment")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(messageType = MessageTypeEnum.COMMENT)
    public ResponseVO postComment(@NotEmpty String videoId, Integer replyCommentId, @NotEmpty String content, String imgPath) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        videoCommentService.postComment(userInfoRedisDto.getUserId(), videoId, replyCommentId, content, imgPath);
        return getSuccessResponseVO(null);
    }

    /**
     * 分页获取一级评论（不需要登录）：置顶评论每个分页都带上，未置顶评论按排序类型分页
     *
     * @param videoId   视频ID
     * @param pageNo    页码
     * @param pageSize  每页数量
     * @param orderType 排序类型：0最新，1最热
     */
    @PostMapping("/loadComment")
    public ResponseVO loadComment(@NotEmpty String videoId, Integer pageNo, Integer pageSize, Integer orderType) {
        return getSuccessResponseVO(videoCommentService.loadComment(videoId, pageNo, pageSize, orderType));
    }

    /**
     * 获取一级评论下的评论（不需要登录），按发布时间升序
     *
     * @param pCommentId 一级评论ID
     */
    @PostMapping("/loadChildComment")
    public ResponseVO loadChildComment(@NotNull Integer pCommentId) {
        return getSuccessResponseVO(videoCommentService.loadChildComment(pCommentId));
    }

    /**
     * 置顶评论（需要登录，事务）：只有视频 up 主可以置顶，只有一级评论可以置顶
     *
     * @param commentId 评论ID
     */
    @PostMapping("/pinComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO pinComment(@NotNull Integer commentId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        videoCommentService.pinComment(userInfoRedisDto.getUserId(), commentId);
        return getSuccessResponseVO(null);
    }

    /**
     * 取消置顶评论（需要登录，事务）：只有视频 up 主可以取消置顶
     *
     * @param commentId 评论ID
     */
    @PostMapping("/unpinComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO unpinComment(@NotNull Integer commentId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        videoCommentService.unpinComment(userInfoRedisDto.getUserId(), commentId);
        return getSuccessResponseVO(null);
    }

    /**
     * 删除评论（需要登录，分布式事务）：视频 up 主或评论发布者可以删除，
     * 一级评论删除时同时删除全部子评论并减少视频评论数一个
     *
     * @param commentId 评论ID
     */
    @PostMapping("/delComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delComment(@NotNull Integer commentId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        videoCommentService.delComment(userInfoRedisDto.getUserId(), commentId);
        return getSuccessResponseVO(null);
    }
}

