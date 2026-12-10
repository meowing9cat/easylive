package com.easylive.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * 视频播放信息（resource 播放视频时写入redis播放处理队列，由 web 的队列任务消费后落库）
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class VideoPlayInfoDto implements Serializable {

    /**
     * 播放的视频ID
     */
    private String videoId;

    /**
     * 播放的分P索引（不是分P ID）
     */
    private Integer partIndex;

    /**
     * 播放用户ID（未登录时为空）
     */
    private String userId;

    public String getVideoId() {
        return videoId;
    }

    public void setVideoId(String videoId) {
        this.videoId = videoId;
    }

    public Integer getPartIndex() {
        return partIndex;
    }

    public void setPartIndex(Integer partIndex) {
        this.partIndex = partIndex;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "视频ID:" + videoId + "，分P索引:" + partIndex + "，用户ID:" + userId;
    }
}
