package com.easylive.common.entity.po;

import com.easylive.common.entity.enums.DateTimePatternEnum;
import com.easylive.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 用户关注表
 */
public class UserFocus implements Serializable {


	/**
	 * 自增ID
	 */
	private Integer id;

	/**
	 * 关注者(粉丝)ID
	 */
	private String followerUserId;

	/**
	 * 被关注者(UP主)ID
	 */
	private String beFollowedUserId;

	/**
	 * 关注时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date focusTime;


	public void setId(Integer id){
		this.id = id;
	}

	public Integer getId(){
		return this.id;
	}

	public void setFollowerUserId(String followerUserId){
		this.followerUserId = followerUserId;
	}

	public String getFollowerUserId(){
		return this.followerUserId;
	}

	public void setBeFollowedUserId(String beFollowedUserId){
		this.beFollowedUserId = beFollowedUserId;
	}

	public String getBeFollowedUserId(){
		return this.beFollowedUserId;
	}

	public void setFocusTime(Date focusTime){
		this.focusTime = focusTime;
	}

	public Date getFocusTime(){
		return this.focusTime;
	}

	@Override
	public String toString (){
		return "自增ID:"+(id == null ? "空" : id)+"，关注者(粉丝)ID:"+(followerUserId == null ? "空" : followerUserId)+"，被关注者(UP主)ID:"+(beFollowedUserId == null ? "空" : beFollowedUserId)+"，关注时间:"+(focusTime == null ? "空" : DateUtil.format(focusTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
	}
}
