package com.easylive.controller;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.entity.dto.BulletCommentDto;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.VideoBulletCommentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;


@RestController
@RequestMapping("/bulletComment")
@Validated
public class BulletCommentController extends ABaseController {

    @Resource
    private VideoBulletCommentService videoBulletCommentService;

    /**
     * 发送弹幕（需要登录，分布式事务：弹幕入库 + web 视频弹幕数 +1）
     *
     * @param partId 分P ID
     * @param time   弹幕出现的时间(秒)
     * @param mode   展示位置：0滚动，1顶部，2底部
     * @param color  弹幕颜色(十六进制)
     * @param text   弹幕内容
     */
    @PostMapping("/postBulletComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO postBulletComment(@NotEmpty String partId, @NotNull Integer time, @NotNull Integer mode,
                                        @NotEmpty String color, @NotEmpty String text) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        videoBulletCommentService.postBulletComment(userInfoRedisDto.getUserId(), partId, time, mode, color, text);
        return getSuccessResponseVO(null);
    }

    /**
     * 加载分P的弹幕（不需要登录，视频不存在或不允许发弹幕时返回空集合）
     *
     * @param partId 分P ID
     */
    @PostMapping("/loadBulletComment")
    public ResponseVO loadBulletComment(@NotEmpty String partId) {
        List<BulletCommentDto> bulletCommentList = videoBulletCommentService.loadBulletComment(partId);
        return getSuccessResponseVO(bulletCommentList);
    }

    /**
     * 删除弹幕（需要登录，事务：弹幕删除 + web 视频弹幕数 -1）
     * 只能删自己发的弹幕，或者视频 up 主删自己视频下的弹幕
     *
     * @param bulletCommentId 弹幕ID
     */
    @PostMapping("/delBulletComment")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delBulletComment(@NotNull Integer bulletCommentId) {
        // 登录校验由切面完成，这里取登录用户
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        videoBulletCommentService.delBulletComment(userInfoRedisDto.getUserId(), bulletCommentId);
        return getSuccessResponseVO(null);
    }
}

