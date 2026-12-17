package com.easylive.api.provider;


import com.easylive.controller.ABaseController;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.query.UserInfoQuery;
import com.easylive.service.UserInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(Constants.PATH_INNER + "/userInfo")
@Validated
public class UserInfoApi extends ABaseController {

    @Resource
    private UserInfoService userInfoService;

    /**
     * 批量根据用户ID查询用户信息（interact 组装评论昵称、头像时调用）
     *
     * @param userIdList 用户ID集合
     * @return 用户信息列表，入参为空时返回空集合
     */
    @PostMapping("/getUserInfoByUserIdList")
    public List<UserInfo> getUserInfoByUserIdList(@RequestBody List<String> userIdList) {
        if (userIdList == null || userIdList.isEmpty()) {
            return new ArrayList<>();
        }
        UserInfoQuery userInfoQuery = new UserInfoQuery();
        userInfoQuery.setUserIdList(userIdList);
        return userInfoService.findListByParam(userInfoQuery);
    }

    /**
     * 原子增减用户硬币（interact 投币时调用）：
     * 正数增加（当前硬币、累计硬币同时增加），负数减少（只减当前硬币），
     * 更新后当前硬币不能为负数，硬币不够时更新0行
     *
     * @param userId    用户ID
     * @param coinCount 硬币变化数量（增加传正数，减少传负数）
     * @return 更新条数（0 表示没有更新，如硬币不足）
     */
    @PostMapping("/updateCoinCount")
    public Integer updateCoinCount(@RequestParam("userId") String userId, @RequestParam("coinCount") Integer coinCount) {
        return userInfoService.updateCoinCount(userId, coinCount);
    }
}

