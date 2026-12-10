package com.easylive.entity.po;

import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * 视频上传/审核表
 */
public class VideoInfoPost implements Serializable {


	/**
	 * 视频ID
	 */
	private String videoId;

	/**
	 * 上传者ID
	 */
	private String userId;

	/**
	 * 视频名称
	 */
	private String videoName;

	/**
	 * 封面路径
	 */
	private String videoCover;

	/**
	 * 一级分区ID
	 */
	private Integer pCategoryId;

	/**
	 * 二级分区ID
	 */
	private Integer categoryId;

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
	 * 是否允许发评论(0否1是)
	 */
	private Integer allowComment;

	/**
	 * 是否允许发弹幕(0否1是)
	 */
	private Integer allowBulletComment;

	/**
	 * 0:转码中 1:转码失败 2:待审核 3:审核成功 4:审核失败
	 */
	private Integer status;

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

	/**
	 * 最后更新时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastUpdateTime;

    private List<VideoPartInfoPost> videoPartInfoPostList;

	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setVideoName(String videoName){
		this.videoName = videoName;
	}

	public String getVideoName(){
		return this.videoName;
	}

	public void setVideoCover(String videoCover){
		this.videoCover = videoCover;
	}

	public String getVideoCover(){
		return this.videoCover;
	}

	public void setpCategoryId(Integer pCategoryId){
		this.pCategoryId = pCategoryId;
	}

	public Integer getpCategoryId(){
		return this.pCategoryId;
	}

	public void setCategoryId(Integer categoryId){
		this.categoryId = categoryId;
	}

	public Integer getCategoryId(){
		return this.categoryId;
	}

	public void setTags(String tags){
		this.tags = tags;
	}

	public String getTags(){
		return this.tags;
	}

	public void setIntroduction(String introduction){
		this.introduction = introduction;
	}

	public String getIntroduction(){
		return this.introduction;
	}

	public void setDuration(Integer duration){
		this.duration = duration;
	}

	public Integer getDuration(){
		return this.duration;
	}

	public void setAllowComment(Integer allowComment){
		this.allowComment = allowComment;
	}

	public Integer getAllowComment(){
		return this.allowComment;
	}

	public void setAllowBulletComment(Integer allowBulletComment){
		this.allowBulletComment = allowBulletComment;
	}

	public Integer getAllowBulletComment(){
		return this.allowBulletComment;
	}

	public void setStatus(Integer status){
		this.status = status;
	}

	public Integer getStatus(){
		return this.status;
	}

	public void setCreateTime(Date createTime){
		this.createTime = createTime;
	}

	public Date getCreateTime(){
		return this.createTime;
	}

	public void setLastUpdateTime(Date lastUpdateTime){
		this.lastUpdateTime = lastUpdateTime;
	}

	public Date getLastUpdateTime(){
		return this.lastUpdateTime;
	}

    public List<VideoPartInfoPost> getVideoPartInfoPostList() {
        return videoPartInfoPostList;
    }

    public void setVideoPartInfoPostList(List<VideoPartInfoPost> videoPartInfoPostList) {
        this.videoPartInfoPostList = videoPartInfoPostList;
    }

    @Override
	public String toString (){
		return "视频ID:"+(videoId == null ? "空" : videoId)+"，上传者ID:"+(userId == null ? "空" : userId)+"，视频名称:"+(videoName == null ? "空" : videoName)+"，封面路径:"+(videoCover == null ? "空" : videoCover)+"，一级分区ID:"+(pCategoryId == null ? "空" : pCategoryId)+"，二级分区ID:"+(categoryId == null ? "空" : categoryId)+"，标签(英文逗号分隔):"+(tags == null ? "空" : tags)+"，简介:"+(introduction == null ? "空" : introduction)+"，时长(秒):"+(duration == null ? "空" : duration)+"，是否允许发评论(0否1是):"+(allowComment == null ? "空" : allowComment)+"，是否允许发弹幕(0否1是):"+(allowBulletComment == null ? "空" : allowBulletComment)+"，0:转码中 1:转码失败 2:待审核 3:审核成功 4:审核失败:"+(status == null ? "空" : status)+"，创建时间:"+(createTime == null ? "空" : DateUtil.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+"，最后更新时间:"+(lastUpdateTime == null ? "空" : DateUtil.format(lastUpdateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
	}
}
