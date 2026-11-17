package com.easylive.common.entity.query;


/**
 * 视频弹幕表参数
 */
public class VideoBulletCommentQuery extends BaseParam {


	/**
	 * 弹幕自增ID
	 */
	private Integer bulletCommentId;

	/**
	 * 视频ID
	 */
	private String videoId;

	private String videoIdFuzzy;

	/**
	 * 分P ID
	 */
	private String partId;

	private String partIdFuzzy;

	/**
	 * 发送用户ID
	 */
	private String userId;

	private String userIdFuzzy;

	/**
	 * 弹幕出现的时间(秒)
	 */
	private Integer time;

	/**
	 * 展示位置：0滚动，1顶部，2底部
	 */
	private Integer mode;

	/**
	 * 弹幕颜色(十六进制)
	 */
	private String color;

	private String colorFuzzy;

	/**
	 * 弹幕发送时间
	 */
	private String postTime;

	private String postTimeStart;

	private String postTimeEnd;

	/**
	 * 弹幕内容
	 */
	private String text;

	private String textFuzzy;


	public void setBulletCommentId(Integer bulletCommentId){
		this.bulletCommentId = bulletCommentId;
	}

	public Integer getBulletCommentId(){
		return this.bulletCommentId;
	}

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

	public void setPartId(String partId){
		this.partId = partId;
	}

	public String getPartId(){
		return this.partId;
	}

	public void setPartIdFuzzy(String partIdFuzzy){
		this.partIdFuzzy = partIdFuzzy;
	}

	public String getPartIdFuzzy(){
		return this.partIdFuzzy;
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

	public void setTime(Integer time){
		this.time = time;
	}

	public Integer getTime(){
		return this.time;
	}

	public void setMode(Integer mode){
		this.mode = mode;
	}

	public Integer getMode(){
		return this.mode;
	}

	public void setColor(String color){
		this.color = color;
	}

	public String getColor(){
		return this.color;
	}

	public void setColorFuzzy(String colorFuzzy){
		this.colorFuzzy = colorFuzzy;
	}

	public String getColorFuzzy(){
		return this.colorFuzzy;
	}

	public void setPostTime(String postTime){
		this.postTime = postTime;
	}

	public String getPostTime(){
		return this.postTime;
	}

	public void setPostTimeStart(String postTimeStart){
		this.postTimeStart = postTimeStart;
	}

	public String getPostTimeStart(){
		return this.postTimeStart;
	}
	public void setPostTimeEnd(String postTimeEnd){
		this.postTimeEnd = postTimeEnd;
	}

	public String getPostTimeEnd(){
		return this.postTimeEnd;
	}

	public void setText(String text){
		this.text = text;
	}

	public String getText(){
		return this.text;
	}

	public void setTextFuzzy(String textFuzzy){
		this.textFuzzy = textFuzzy;
	}

	public String getTextFuzzy(){
		return this.textFuzzy;
	}

}
