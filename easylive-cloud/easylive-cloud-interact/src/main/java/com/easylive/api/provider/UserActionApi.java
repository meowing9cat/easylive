package com.easylive.api.provider;


import com.easylive.controller.ABaseController;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UserActionStatusDto;
import com.easylive.service.UserActionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


/**
 * 用户行为内部接口（web 查视频详情时补充当前用户对视频的操作状态，user_action 表归属 interact）
 */
@RestController
@RequestMapping(Constants.PATH_INNER + "/userAction")
@Validated
public class UserActionApi extends ABaseController {

    @Resource
    private UserActionService userActionService;

    /**
     * 查询用户对视频的操作状态（是否点赞、投币、收藏）
     *
     * @param userId  用户ID
     * @param videoId 视频ID
     */
    @PostMapping("/getUserActionStatus")
    public UserActionStatusDto getUserActionStatus(@RequestParam("userId") String userId,
                                                   @RequestParam("videoId") String videoId) {
        return userActionService.getUserActionStatus(userId, videoId);
    }

}

