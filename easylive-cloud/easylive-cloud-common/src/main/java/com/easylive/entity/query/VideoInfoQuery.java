package com.easylive.entity.query;


/**
 * 正式视频信息表参数
 */
public class VideoInfoQuery extends BaseParam {


	/**
	 * 视频ID
	 */
	private String videoId;

	private String videoIdFuzzy;

	/**
	 * 上传者ID
	 */
	private String userId;

	private String userIdFuzzy;

	/**
	 * 视频名称
	 */
	private String videoName;

	private String videoNameFuzzy;

	/**
	 * 封面路径
	 */
	private String videoCover;

	private String videoCoverFuzzy;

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

	private String tagsFuzzy;

	/**
	 * 简介
	 */
	private String introduction;

	private String introductionFuzzy;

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
	private String createTime;

	private String createTimeStart;

	private String createTimeEnd;

	/**
	 * 最后更新时间
	 */
	private String lastUpdateTime;

	private String lastUpdateTimeStart;

	private String lastUpdateTimeEnd;

	/**
	 * 最后播放时间
	 */
	private String lastPlayTime;

	private String lastPlayTimeStart;

	private String lastPlayTimeEnd;

	/**
	 * 是否联表查询UP主信息（昵称、头像、签名），非数据库字段
	 */
	private Boolean queryUserInfo;

	/**
	 * 是否联表查询当前用户是否关注了UP主，非数据库字段
	 */
	private Boolean queryFocus;

	/**
	 * 当前登录用户ID（查询关注关系用，未登录为空），非数据库字段
	 */
	private String currentUserId;


	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setVideoIdFuzzy(String videoIdFuzzy){
		this.videoIdFuzzy = videoIdFuzzy;
	}

	public String getVideoIdFuzzy(){
		return this.videoIdFuzzy;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setUserIdFuzzy(String userIdFuzzy){
		this.userIdFuzzy = userIdFuzzy;
	}

	public String getUserIdFuzzy(){
		return this.userIdFuzzy;
	}

	public void setVideoName(String videoName){
		this.videoName = videoName;
	}

	public String getVideoName(){
		return this.videoName;
	}

	public void setVideoNameFuzzy(String videoNameFuzzy){
		this.videoNameFuzzy = videoNameFuzzy;
	}

	public String getVideoNameFuzzy(){
		return this.videoNameFuzzy;
	}

	public void setVideoCover(String videoCover){
		this.videoCover = videoCover;
	}

	public String getVideoCover(){
		return this.videoCover;
	}

	public void setVideoCoverFuzzy(String videoCoverFuzzy){
		this.videoCoverFuzzy = videoCoverFuzzy;
	}

	public String getVideoCoverFuzzy(){
		return this.videoCoverFuzzy;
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

	public void setTagsFuzzy(String tagsFuzzy){
		this.tagsFuzzy = tagsFuzzy;
	}

	public String getTagsFuzzy(){
		return this.tagsFuzzy;
	}

	public void setIntroduction(String introduction){
		this.introduction = introduction;
	}

	public String getIntroduction(){
		return this.introduction;
	}

	public void setIntroductionFuzzy(String introductionFuzzy){
		this.introductionFuzzy = introductionFuzzy;
	}

	public String getIntroductionFuzzy(){
		return this.introductionFuzzy;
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

	public void setCreateTime(String createTime){
		this.createTime = createTime;
	}

	public String getCreateTime(){
		return this.createTime;
	}

	public void setCreateTimeStart(String createTimeStart){
		this.createTimeStart = createTimeStart;
	}

	public String getCreateTimeStart(){
		return this.createTimeStart;
	}
	public void setCreateTimeEnd(String createTimeEnd){
		this.createTimeEnd = createTimeEnd;
	}

	public String getCreateTimeEnd(){
		return this.createTimeEnd;
	}

	public void setLastUpdateTime(String lastUpdateTime){
		this.lastUpdateTime = lastUpdateTime;
	}

	public String getLastUpdateTime(){
		return this.lastUpdateTime;
	}

	public void setLastUpdateTimeStart(String lastUpdateTimeStart){
		this.lastUpdateTimeStart = lastUpdateTimeStart;
	}

	public String getLastUpdateTimeStart(){
		return this.lastUpdateTimeStart;
	}
	public void setLastUpdateTimeEnd(String lastUpdateTimeEnd){
		this.lastUpdateTimeEnd = lastUpdateTimeEnd;
	}

	public String getLastUpdateTimeEnd(){
		return this.lastUpdateTimeEnd;
	}

	public void setLastPlayTime(String lastPlayTime){
		this.lastPlayTime = lastPlayTime;
	}

	public String getLastPlayTime(){
		return this.lastPlayTime;
	}

	public void setLastPlayTimeStart(String lastPlayTimeStart){
		this.lastPlayTimeStart = lastPlayTimeStart;
	}

	public String getLastPlayTimeStart(){
		return this.lastPlayTimeStart;
	}
	public void setLastPlayTimeEnd(String lastPlayTimeEnd){
		this.lastPlayTimeEnd = lastPlayTimeEnd;
	}

	public String getLastPlayTimeEnd(){
		return this.lastPlayTimeEnd;
	}

	public void setQueryUserInfo(Boolean queryUserInfo){
		this.queryUserInfo = queryUserInfo;
	}

	public Boolean getQueryUserInfo(){
		return this.queryUserInfo;
	}

	public void setQueryFocus(Boolean queryFocus){
		this.queryFocus = queryFocus;
	}

	public Boolean getQueryFocus(){
		return this.queryFocus;
	}

	public void setCurrentUserId(String currentUserId){
		this.currentUserId = currentUserId;
	}

	public String getCurrentUserId(){
		return this.currentUserId;
	}

}
