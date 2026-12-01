package com.easylive.entity.dto;

import java.io.Serializable;

/**
 * 系统设置（不建表，保存在 redis 中）
 */
public class SysSettingDto implements Serializable {

    /**
     * 注册时获得的硬币数量
     */
    private Integer registerCoinCount = 10;

    /**
     * 上传视频获得的硬币数量
     */
    private Integer postVideoCoinCount = 5;

    /**
     * 单个分P文件大小限制（MB）
     */
    private Integer videoSize = 20;

    /**
     * 一个稿件分P数量限制
     */
    private Integer videoPcount = 10;

    public Integer getRegisterCoinCount() {
        return registerCoinCount;
    }

    public void setRegisterCoinCount(Integer registerCoinCount) {
        this.registerCoinCount = registerCoinCount;
    }

    public Integer getPostVideoCoinCount() {
        return postVideoCoinCount;
    }

    public void setPostVideoCoinCount(Integer postVideoCoinCount) {
        this.postVideoCoinCount = postVideoCoinCount;
    }

    public Integer getVideoSize() {
        return videoSize;
    }

    public void setVideoSize(Integer videoSize) {
        this.videoSize = videoSize;
    }

    public Integer getVideoPcount() {
        return videoPcount;
    }

    public void setVideoPcount(Integer videoPcount) {
        this.videoPcount = videoPcount;
    }
}
