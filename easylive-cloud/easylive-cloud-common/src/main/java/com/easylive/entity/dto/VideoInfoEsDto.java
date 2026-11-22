package com.easylive.entity.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.easylive.entity.po.VideoInfo;

import java.io.Serializable;

/**
 * 保存到ES中的视频信息（视频搜索时展示的数据，不再回查MySQL）
 */
public class VideoInfoEsDto implements Serializable {

    /**
     * 视频ID（同时也是ES文档id）
     */
    private String videoId;

    /**
     * 上传者ID
     */
    private String userId;

    /**
     * 上传者昵称（从用户信息中补全，不落ES）
     */
    private String nickName;

    /**
     * 封面路径
     */
    private String videoCover;

    /**
     * 视频名称
     */
    private String videoName;

    /**
     * 标签(英文逗号分隔)
     */
    private String tags;

    /**
     * 简介
     */
    private String introduction;

    /**
     * 时长(秒)
     */
    private Integer duration;

    /**
     * 播放量
     */
    private Integer playCount = 0;

    /**
     * 弹幕数
     */
    private Integer bulletCommentCount = 0;

    /**
     * 收藏数
     */
    private Integer collectCount = 0;

    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    public static VideoInfoEsDto fromVideoInfo(VideoInfo videoInfo) {
        if (videoInfo == null) {
            return null;
        }
        VideoInfoEsDto dto = new VideoInfoEsDto();
        dto.setVideoId(videoInfo.getVideoId());
        dto.setUserId(videoInfo.getUserId());
        dto.setVideoCover(videoInfo.getVideoCover());
        dto.setVideoName(videoInfo.getVideoName());
        dto.setTags(videoInfo.getTags());
        dto.setIntroduction(videoInfo.getIntroduction());
        dto.setDuration(videoInfo.getDuration());
        return dto;
    }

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

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getVideoCover() {
        return videoCover;
    }

    public void setVideoCover(String videoCover) {
        this.videoCover = videoCover;
    }

    public String getVideoName() {
        return videoName;
    }

    public void setVideoName(String videoName) {
        this.videoName = videoName;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getPlayCount() {
        return playCount;
    }

    public void setPlayCount(Integer playCount) {
        this.playCount = playCount;
    }

    public Integer getBulletCommentCount() {
        return bulletCommentCount;
    }

    public void setBulletCommentCount(Integer bulletCommentCount) {
        this.bulletCommentCount = bulletCommentCount;
    }

    public Integer getCollectCount() {
        return collectCount;
    }

    public void setCollectCount(Integer collectCount) {
        this.collectCount = collectCount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
