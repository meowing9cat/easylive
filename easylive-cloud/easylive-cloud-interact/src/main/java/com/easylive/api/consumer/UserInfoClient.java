package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * interact 调用 web 的内部接口（用户数据归属 web，interact 不能直接查用户表）
 * contextId 与 VideoClient 区分开，避免两个 Feign 客户端指向同一服务时 bean 重名
 */
@FeignClient(name = Constants.SERVER_NAME_WEB, contextId = "interactUserInfoClient")
public interface UserInfoClient {

    /**
     * 批量根据用户ID查询用户信息（组装评论的昵称、头像）
     *
     * @param userIdList 用户ID集合
     * @return 用户信息列表，不存在的用户不返回
     */
    @PostMapping(Constants.PATH_INNER + "/userInfo/getUserInfoByUserIdList")
    List<UserInfo> getUserInfoByUserIdList(@RequestBody List<String> userIdList);

    /**
     * 原子增减用户硬币（投币时扣减投币人硬币、增加 up 主硬币）：
     * 正数增加（当前硬币、累计硬币同时增加），负数减少（只减当前硬币），
     * 更新后当前硬币不能为负数，硬币不够时不更新
     *
     * @param userId    用户ID
     * @param coinCount 硬币变化数量（增加传正数，减少传负数）
     * @return 更新条数（0 表示没有更新，如硬币不足）
     */
    @PostMapping(Constants.PATH_INNER + "/userInfo/updateCoinCount")
    Integer updateCoinCount(@RequestParam("userId") String userId, @RequestParam("coinCount") Integer coinCount);
}
