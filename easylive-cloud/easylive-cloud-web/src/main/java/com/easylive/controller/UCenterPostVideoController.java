package com.easylive.controller;

import com.easylive.annotation.GlobalInterceptor;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.service.UCenterPostVideoService;
import com.easylive.utils.JsonUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/uCenter")
@Validated
public class UCenterPostVideoController extends ABaseController {

    @Resource
    private UCenterPostVideoService uCenterPostVideoService;

    /**
     * 投稿视频（新增或修改）
     *
     * @param videoId            视频ID（空：新增；非空：修改）
     * @param videoCover         封面路径（相对项目文件夹中文件部分的路径，如 cover/20260101/xxx.jpg）
     * @param videoName          视频名称
     * @param pCategoryId        一级分区ID
     * @param categoryId         二级分区ID（可空，可以仅属于一级分区）
     * @param tags               标签（英文逗号分隔）
     * @param introduction       简介
     * @param allowComment       是否允许发评论（0否1是）
     * @param allowBulletComment 是否允许发弹幕（0否1是）
     * @param partListJson       分P列表 JSON，至少包含 partName，新增分P还要传 uploadId，旧分P要传partId
     */
    @PostMapping("/postVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO postVideo(String videoId,
                                @NotEmpty String videoCover,
                                @NotEmpty String videoName,
                                @NotNull Integer pCategoryId,
                                Integer categoryId,
                                String tags,
                                String introduction,
                                @NotNull Integer allowComment,
                                @NotNull Integer allowBulletComment,
                                @NotEmpty String partListJson) {
        UserInfoRedisDto userInfoRedisDto = getUserInfoRedis();

        // 分P列表：新增分P要传 uploadId，已有分P要传 partId
        List<VideoPartInfoPost> partList = JsonUtils.convertJsonArray2List(partListJson, VideoPartInfoPost.class);

        // 视频信息：封面、名称、分区等由本接口传入，videoId/userId/status 由 service 赋值
        VideoInfoPost videoInfoPost = new VideoInfoPost();
        videoInfoPost.setVideoCover(videoCover);
        videoInfoPost.setVideoName(videoName);
        videoInfoPost.setpCategoryId(pCategoryId);
        videoInfoPost.setCategoryId(categoryId);
        videoInfoPost.setTags(tags);
        videoInfoPost.setIntroduction(introduction);
        videoInfoPost.setAllowComment(allowComment);
        videoInfoPost.setAllowBulletComment(allowBulletComment);

        // 校验封面文件、分区、分P并入库，主体逻辑在 service 中
        String postVideoId = uCenterPostVideoService.postVideo(videoId, userInfoRedisDto.getUserId(), videoInfoPost, partList);
        return getSuccessResponseVO(postVideoId);
    }
}

