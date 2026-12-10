package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * admin 调用 web 的视频服务（内部接口，视频数据归属 web）
 */
@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface VideoClient {

    /**
     * 待审核视频列表（状态固定，无参数）
     */
    @PostMapping(Constants.PATH_INNER + "/video/getPendingVideoInfoList")
    PaginationResultVO<VideoInfoPost> getPendingVideoInfoList();

    /**
     * 审核视频：status 3 审核成功、4 审核失败，reason 为审核失败原因
     * 返回 ResponseVO：web 侧业务异常会被转成 status=error（info 为错误信息）返回
     */
    @PostMapping(Constants.PATH_INNER + "/video/auditVideoStatus")
    ResponseVO auditVideoStatus(@RequestParam("videoId") String videoId, @RequestParam("status") Integer status,
                                @RequestParam(value = "reason", required = false) String reason);
}
