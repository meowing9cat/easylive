package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoInfoPost;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * interact 调用 web 的内部接口（视频数据归属 web，interact 不能直接查视频表）
 */
@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface VideoClient {

    /**
     * 根据视频ID获取视频稿件信息（发送消息时取 up 主ID、审核状态）
     *
     * @param videoId 视频ID
     * @return 稿件信息，视频不存在时返回 null
     */
    @PostMapping(Constants.PATH_INNER + "/video/getVideoInfoPostByVideoId")
    VideoInfoPost getVideoInfoPostByVideoId(@RequestParam("videoId") String videoId);
}
