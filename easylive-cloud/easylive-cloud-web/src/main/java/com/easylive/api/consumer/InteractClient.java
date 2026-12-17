package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UserActionStatusDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * web 调用 interact 的内部接口（user_action 等表归属 interact，web 不直查）
 */
@FeignClient(name = Constants.SERVER_NAME_INTERACT)
public interface InteractClient {

    /**
     * 查询用户对视频的操作状态（是否点赞、投币、收藏）
     *
     * @param userId  用户ID
     * @param videoId 视频ID
     */
    @PostMapping(Constants.PATH_INNER + "/userAction/getUserActionStatus")
    UserActionStatusDto getUserActionStatus(@RequestParam("userId") String userId, @RequestParam("videoId") String videoId);

}

