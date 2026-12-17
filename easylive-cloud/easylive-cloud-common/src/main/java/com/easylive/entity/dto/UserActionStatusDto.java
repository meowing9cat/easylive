package com.easylive.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * 用户对视频的操作状态（user_action 表归属 interact，web 查视频详情时通过内部接口补充）
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserActionStatusDto implements Serializable {

    /**
     * 视频ID
     */
    private String videoId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 是否点过赞
     */
    private Boolean liked;

    /**
     * 是否投过币
     */
    private Boolean coined;

    /**
     * 是否收藏过
     */
    private Boolean collected;

    public String getVideoId() {
        return videoId;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Boolean getLiked() {
        return liked;
    }

    public void setLiked(Boolean liked) {
        this.liked = liked;
    }

    public Boolean getCoined() {
        return coined;
    }

    public void setCoined(Boolean coined) {
        this.coined = coined;
    }

    public Boolean getCollected() {
        return collected;
    }

    public void setCollected(Boolean collected) {
        this.collected = collected;
    }

    @Override
    public String toString() {
        return "视频ID:" + videoId + "，用户ID:" + userId + "，是否点赞:" + liked + "，是否投币:" + coined + "，是否收藏:" + collected;
    }
}
