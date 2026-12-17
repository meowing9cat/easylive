package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.enums.VideoRecommendTypeEnum;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.entity.query.VideoPartInfoQuery;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.service.VideoInfoService;
import com.easylive.service.VideoPartInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;


@RestController
@RequestMapping("/video")
@Validated
public class VideoController extends ABaseController {

    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private VideoPartInfoService videoPartInfoService;

    @Resource
    private RedisComponent redisComponent;

    /**
     * 当前登录用户ID，未登录返回 null（查关注关系、点赞等用）
     */
    private String getCurrentUserId() {
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();
        return userInfoRedisDto == null ? null : userInfoRedisDto.getUserId();
    }

    /**
     * 首页推荐视频：只查正式表中 recommend_type 为已推荐的视频，最近更新的在前
     * 联表查UP主信息
     */
    @PostMapping("/getRecommendedVideo")
    public ResponseVO getRecommendedVideo() {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setRecommendType(VideoRecommendTypeEnum.RECOMMEND.getRecommendType());
        videoInfoQuery.setOrderBy("v.last_update_time desc");
        return getSuccessResponseVO(videoInfoService.findListByParam(videoInfoQuery));
    }

    /**
     * 视频列表：按一级、二级分区分页查询正式表，最近更新的在前
     * 联表查UP主信息
     */
    @PostMapping("/getVideoInfoList")
    public ResponseVO getVideoInfoList(Integer pageNo, Integer pageSize, Integer pCategoryId, Integer categoryId) {
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setPageNo(pageNo);
        videoInfoQuery.setPageSize(pageSize);
        videoInfoQuery.setRecommendType(VideoRecommendTypeEnum.NOT_RECOMMEND.getRecommendType());
        videoInfoQuery.setpCategoryId(pCategoryId);
        videoInfoQuery.setCategoryId(categoryId);
        videoInfoQuery.setQueryUserInfo(true);
        videoInfoQuery.setOrderBy("v.last_update_time desc");
        return getSuccessResponseVO(videoInfoService.findListByPage(videoInfoQuery));
    }

    /**
     * 视频详情：视频必须在正式表中存在（不存在的抛参数异常），
     * 带UP主信息、当前用户是否关注了UP主，登录用户补充是否点赞、投币、收藏（interact 提供）
     */
    @PostMapping("/getVideoInfo")
    public ResponseVO getVideoInfo(@NotEmpty String videoId) {
        return getSuccessResponseVO(videoInfoService.getVideoInfoDetail(videoId, getCurrentUserId()));
    }

    /**
     * 视频的全部分P：按分P顺序（part_index）返回，视频必须存在于正式表
     */
    @PostMapping("/getVideoPartInfoList")
    public ResponseVO getVideoPartInfoList(@NotEmpty String videoId) {
        // 视频不存在说明参数有问题（可能由直接调接口引起），不返回详细提示
        if (videoInfoService.getVideoInfoByVideoId(videoId) == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }
        VideoPartInfoQuery videoPartInfoQuery = new VideoPartInfoQuery();
        videoPartInfoQuery.setVideoId(videoId);
        videoPartInfoQuery.setOrderBy("v.part_index asc");
        return getSuccessResponseVO(videoPartInfoService.findListByParam(videoPartInfoQuery));
    }

    /**
     * 视频当前在线人数：前端在视频页面每6秒调用一次（心跳），
     * 先把当前设备在该分P的播放时间戳更新为当前时间，再返回该分P在线设备数量；
     * 播放量由播放队列统计（m3u8 请求入队后 web 消费 +1），这里不再增加播放量
     */
    @PostMapping("/getVideoCurrentPlayCount")
    public ResponseVO getVideoCurrentPlayCount(@NotEmpty String partId, @NotEmpty String deviceId) {
        return getSuccessResponseVO(redisComponent.getVideoPlayCount(partId, deviceId));
    }
}


