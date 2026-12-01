package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/setting")
@Validated
public class SysSettingController extends ABaseController {

    @Resource
    private RedisComponent redisComponent;

    /**
     * 获取系统设置（缓存不存在时按默认值创建对象并返回）
     */
    @PostMapping("/getSysSetting")
    public ResponseVO getSysSetting() {
        return getSuccessResponseVO(redisComponent.getSysSetting());
    }

    /**
     * 保存系统设置（参数为空表示不修改该项）
     *
     * @param registerCoinCount  注册时获得的硬币数量
     * @param postVideoCoinCount 上传视频获得的硬币数量
     * @param videoSize          单个分P文件大小限制（MB）
     * @param videoPcount        一个稿件分P数量限制
     */
    @PostMapping("/setSysSetting")
    public ResponseVO setSysSetting(@NotNull Integer registerCoinCount, @NotNull Integer postVideoCoinCount,
                                    @NotNull Integer videoSize, @NotNull Integer videoPcount) {
        // 基于当前设置修改，未传的参数保持原值
        SysSettingDto sysSettingDto = redisComponent.getSysSetting();
        if (registerCoinCount != null) {
            if (registerCoinCount < 0) {
                throw new BusinessException("注册时获得的硬币数量不能小于0");
            }
            sysSettingDto.setRegisterCoinCount(registerCoinCount);
        }
        if (postVideoCoinCount != null) {
            if (postVideoCoinCount < 0) {
                throw new BusinessException("上传视频获得的硬币数量不能小于0");
            }
            sysSettingDto.setPostVideoCoinCount(postVideoCoinCount);
        }
        if (videoSize != null) {
            if (videoSize <= 0) {
                throw new BusinessException("单个分P文件大小限制必须大于0");
            }
            sysSettingDto.setVideoSize(videoSize);
        }
        if (videoPcount != null) {
            if (videoPcount <= 0) {
                throw new BusinessException("一个稿件分P数量限制必须大于0");
            }
            sysSettingDto.setVideoPcount(videoPcount);
        }
        redisComponent.saveSysSetting(sysSettingDto);
        return getSuccessResponseVO(null);
    }
}


