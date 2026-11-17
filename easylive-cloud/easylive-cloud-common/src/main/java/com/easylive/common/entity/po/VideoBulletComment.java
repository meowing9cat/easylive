package com.easylive.common.entity.po;

import com.easylive.common.entity.enums.DateTimePatternEnum;
import com.easylive.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 视频弹幕表
 */
public class VideoBulletComment implements Serializable {


	/**
	 * 弹幕自增ID
	 */
	private Integer bulletCommentId;

	/**
	 * 视频ID
	 */
	private String videoId;

	/**
	 * 分P ID
	 */
	private String partId;

	/**
	 * 发送用户ID
	 */
	private String userId;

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

	/**
	 * 弹幕发送时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date postTime;

	/**
	 * 弹幕内容
	 */
	private String text;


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

	public void setPartId(String partId){
		this.partId = partId;
	}

	public String getPartId(){
		return this.partId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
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

	public void setPostTime(Date postTime){
		this.postTime = postTime;
	}

	public Date getPostTime(){
		return this.postTime;
	}

	public void setText(String text){
		this.text = text;
	}

	public String getText(){
		return this.text;
	}

	@Override
	public String toString (){
		return "弹幕自增ID:"+(bulletCommentId == null ? "空" : bulletCommentId)+"，视频ID:"+(videoId == null ? "空" : videoId)+"，分P ID:"+(partId == null ? "空" : partId)+"，发送用户ID:"+(userId == null ? "空" : userId)+"，弹幕出现的时间(秒):"+(time == null ? "空" : time)+"，展示位置：0滚动，1顶部，2底部:"+(mode == null ? "空" : mode)+"，弹幕颜色(十六进制):"+(color == null ? "空" : color)+"，弹幕发送时间:"+(postTime == null ? "空" : DateUtil.format(postTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()))+"，弹幕内容:"+(text == null ? "空" : text);
	}
}
