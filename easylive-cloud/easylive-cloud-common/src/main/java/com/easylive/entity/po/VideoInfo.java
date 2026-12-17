package com.easylive.entity.po;

import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 正式视频信息表
 */
public class VideoInfo implements Serializable {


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
	 * 播放量
	 */
	private Integer playCount;

	/**
	 * 点赞数
	 */
	private Integer likeCount;

	/**
	 * 投币数
	 */
	private Integer coinCount;

	/**
	 * 收藏数
	 */
	private Integer collectCount;

	/**
	 * 评论数
	 */
	private Integer commentCount;

	/**
	 * 弹幕数
	 */
	private Integer bulletCommentCount;

	/**
	 * 是否允许发评论(0否1是)
	 */
	private Integer allowComment;

	/**
	 * 是否允许发弹幕(0否1是)
	 */
	private Integer allowBulletComment;

	/**
	 * 是否推荐 0未推荐 1已推荐
	 */
	private Integer recommendType;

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

	/**
	 * 最后播放时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastPlayTime;

	/**
	 * 当前登录用户是否点过赞（非数据库字段，查视频详情时由 interact 补充）
	 */
	private Boolean liked;

	/**
	 * 当前登录用户是否投过币（非数据库字段，查视频详情时由 interact 补充）
	 */
	private Boolean coined;

	/**
	 * 当前登录用户是否收藏过（非数据库字段，查视频详情时由 interact 补充）
	 */
	private Boolean collected;

	/**
	 * UP主昵称（非数据库字段，联表 user_info 查询）
	 */
	private String nickName;

	/**
	 * UP主头像（非数据库字段，联表 user_info 查询）
	 */
	private String avatar;

	/**
	 * UP主个性签名（非数据库字段，联表 user_info 查询）
	 */
	private String signature;

	/**
	 * 当前登录用户是否已关注UP主（非数据库字段，联表 user_focus 查询）
	 */
	private Boolean focused;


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

	public void setPlayCount(Integer playCount){
		this.playCount = playCount;
	}

	public Integer getPlayCount(){
		return this.playCount;
	}

	public void setLikeCount(Integer likeCount){
		this.likeCount = likeCount;
	}

	public Integer getLikeCount(){
		return this.likeCount;
	}

	public void setCoinCount(Integer coinCount){
		this.coinCount = coinCount;
	}

	public Integer getCoinCount(){
		return this.coinCount;
	}

	public void setCollectCount(Integer collectCount){
		this.collectCount = collectCount;
	}

	public Integer getCollectCount(){
		return this.collectCount;
	}

	public void setCommentCount(Integer commentCount){
		this.commentCount = commentCount;
	}

	public Integer getCommentCount(){
		return this.commentCount;
	}

	public void setBulletCommentCount(Integer bulletCommentCount){
		this.bulletCommentCount = bulletCommentCount;
	}

	public Integer getBulletCommentCount(){
		return this.bulletCommentCount;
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

	public void setRecommendType(Integer recommendType){
		this.recommendType = recommendType;
	}

	public Integer getRecommendType(){
		return this.recommendType;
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

	public void setLastPlayTime(Date lastPlayTime){
		this.lastPlayTime = lastPlayTime;
	}

	public Date getLastPlayTime(){
		return this.lastPlayTime;
	}

	@Override
	public String toString (){
		return "视频ID:"+(videoId == null ? "空" : videoId)+"，上传者ID:"+(userId == null ? "空" : userId)+"，视频名称:"+(videoName == null ? "空" : videoName)+"，封面路径:"+(videoCover == null ? "空" : videoCover)+"，一级分区ID:"+(pCategoryId == null ? "空" : pCategoryId)+"，二级分区ID:"+(categoryId == null ? "空" : categoryId)+"，标签(英文逗号分隔):"+(tags == null ? "空" : tags)+"，简介:"+(introduction == null ? "空" : introduction)+"，时长(秒):"+(duration == null ? "空" : duration)+"，播放量:"+(playCount == null ? "空" : playCount)+"，点赞数:"+(likeCount == null ? "空" : likeCount)+"，投币数:"+(coinCount == null ? "空" : coinCount)+"，收藏数:"+(collectCount == null ? "空" : collectCount)+"，评论数:"+(commentCount == null ? "空" : commentCount)+"，弹幕数:"+(bulletCommentCount == null ? "空" : bulletCommentCount)+"，是否允许发评论(0否1是):"+(allowComment == null ? "空" : allowComment)+"，是否允许发弹幕(0否1是):"+(allowBulletComment == null ? "空" : allowBulletComment)+"，是否推荐 0未推荐 1已推荐:"+(recommendType == null ? "空" : recommendType)+"，创建时间:"+(createTime == null ? "空" : DateUtil.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+"，最后更新时间:"+(lastUpdateTime == null ? "空" : DateUtil.format(lastUpdateTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+"，最后播放时间:"+(lastPlayTime == null ? "空" : DateUtil.format(lastPlayTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
	}

	public void setLiked(Boolean liked){
		this.liked = liked;
	}

	public Boolean getLiked(){
		return this.liked;
	}

	public void setCoined(Boolean coined){
		this.coined = coined;
	}

	public Boolean getCoined(){
		return this.coined;
	}

	public void setCollected(Boolean collected){
		this.collected = collected;
	}

	public Boolean getCollected(){
		return this.collected;
	}

	public void setNickName(String nickName){
		this.nickName = nickName;
	}

	public String getNickName(){
		return this.nickName;
	}

	public void setAvatar(String avatar){
		this.avatar = avatar;
	}

	public String getAvatar(){
		return this.avatar;
	}

	public void setSignature(String signature){
		this.signature = signature;
	}

	public String getSignature(){
		return this.signature;
	}

	public void setFocused(Boolean focused){
		this.focused = focused;
	}

	public Boolean getFocused(){
		return this.focused;
	}
}
