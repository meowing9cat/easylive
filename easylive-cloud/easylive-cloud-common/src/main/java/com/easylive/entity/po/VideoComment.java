package com.easylive.entity.po;

import com.easylive.entity.enums.DateTimePatternEnum;
import com.easylive.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 视频评论表
 */
public class VideoComment implements Serializable {


	/**
	 * 评论ID
	 */
	private Integer commentId;

	/**
	 * 视频ID
	 */
	private String videoId;

	/**
	 * 视频发布者ID(冗余，方便权限和发通知)
	 */
	private String videoUserId;

	/**
	 * 父级评论ID(0代表一级评论，否则是二级评论)
	 */
	private Integer pCommentId;

	/**
	 * 评论发送者ID
	 */
	private String userId;

	/**
	 * 被回复人的用户ID
	 */
	private String replyUserId;

	/**
	 * 回复内容
	 */
	private String content;

	/**
	 * 评论附带的图片路径(多张可用逗号分隔)
	 */
	private String imgPath;

	/**
	 * 是否置顶(0否 1是)
	 */
	private Integer topType;

	/**
	 * 发布时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date postTime;

	/**
	 * 点赞数量
	 */
	private Integer likeCount;

	/**
	 * 点踩数量
	 */
	private Integer hateCount;

	/**
	 * 评论用户昵称（非数据库字段，查询时由 interact 批量调 web 内部接口补充）
	 */
	private String nickName;

	/**
	 * 评论用户头像（非数据库字段，查询时由 interact 批量调 web 内部接口补充）
	 */
	private String avatar;


	public void setCommentId(Integer commentId){
		this.commentId = commentId;
	}

	public Integer getCommentId(){
		return this.commentId;
	}

	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setVideoUserId(String videoUserId){
		this.videoUserId = videoUserId;
	}

	public String getVideoUserId(){
		return this.videoUserId;
	}

	public void setpCommentId(Integer pCommentId){
		this.pCommentId = pCommentId;
	}

	public Integer getpCommentId(){
		return this.pCommentId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setReplyUserId(String replyUserId){
		this.replyUserId = replyUserId;
	}

	public String getReplyUserId(){
		return this.replyUserId;
	}

	public void setContent(String content){
		this.content = content;
	}

	public String getContent(){
		return this.content;
	}

	public void setImgPath(String imgPath){
		this.imgPath = imgPath;
	}

	public String getImgPath(){
		return this.imgPath;
	}

	public void setTopType(Integer topType){
		this.topType = topType;
	}

	public Integer getTopType(){
		return this.topType;
	}

	public void setPostTime(Date postTime){
		this.postTime = postTime;
	}

	public Date getPostTime(){
		return this.postTime;
	}

	public void setLikeCount(Integer likeCount){
		this.likeCount = likeCount;
	}

	public Integer getLikeCount(){
		return this.likeCount;
	}

	public void setHateCount(Integer hateCount){
		this.hateCount = hateCount;
	}

	public Integer getHateCount(){
		return this.hateCount;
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

	@Override
	public String toString (){
		return "评论ID:"+(commentId == null ? "空" : commentId)+"，视频ID:"+(videoId == null ? "空" : videoId)+"，视频发布者ID(冗余，方便权限和发通知):"+(videoUserId == null ? "空" : videoUserId)+"，父级评论ID(0代表一级评论，否则是二级评论):"+(pCommentId == null ? "空" : pCommentId)+"，评论发送者ID:"+(userId == null ? "空" : userId)+"，被回复人的用户ID:"+(replyUserId == null ? "空" : replyUserId)+"，回复内容:"+(content == null ? "空" : content)+"，评论附带的图片路径(多张可用逗号分隔):"+(imgPath == null ? "空" : imgPath)+"，是否置顶(0否 1是):"+(topType == null ? "空" : topType)+"，发布时间:"+(postTime == null ? "空" : DateUtil.format(postTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+"，点赞数量:"+(likeCount == null ? "空" : likeCount)+"，点踩数量:"+(hateCount == null ? "空" : hateCount);
	}
}
