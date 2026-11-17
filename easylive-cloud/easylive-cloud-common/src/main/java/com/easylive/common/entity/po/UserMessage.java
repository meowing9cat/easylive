package com.easylive.common.entity.po;

import com.easylive.common.entity.enums.DateTimePatternEnum;
import com.easylive.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;


/**
 * 用户消息表
 */
public class UserMessage implements Serializable {


	/**
	 * 消息ID
	 */
	private Integer messageId;

	/**
	 * 发送人ID(系统消息为空)
	 */
	private String sendUserId;

	/**
	 * 接收人ID
	 */
	private String receiveUserId;

	/**
	 * 消息类型：0系统 1点赞 2收藏 3评论 4投币等
	 */
	private Integer messageType;

	/**
	 * 关联的视频ID(如果有)
	 */
	private String videoId;

	/**
	 * 扩展信息(JSON格式，存回复的具体内容、审核原因等)
	 */
	private String extendJson;

	/**
	 * 阅读状态：0未读，1已读
	 */
	private Integer readType;

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;


	public void setMessageId(Integer messageId){
		this.messageId = messageId;
	}

	public Integer getMessageId(){
		return this.messageId;
	}

	public void setSendUserId(String sendUserId){
		this.sendUserId = sendUserId;
	}

	public String getSendUserId(){
		return this.sendUserId;
	}

	public void setReceiveUserId(String receiveUserId){
		this.receiveUserId = receiveUserId;
	}

	public String getReceiveUserId(){
		return this.receiveUserId;
	}

	public void setMessageType(Integer messageType){
		this.messageType = messageType;
	}

	public Integer getMessageType(){
		return this.messageType;
	}

	public void setVideoId(String videoId){
		this.videoId = videoId;
	}

	public String getVideoId(){
		return this.videoId;
	}

	public void setExtendJson(String extendJson){
		this.extendJson = extendJson;
	}

	public String getExtendJson(){
		return this.extendJson;
	}

	public void setReadType(Integer readType){
		this.readType = readType;
	}

	public Integer getReadType(){
		return this.readType;
	}

	public void setCreateTime(Date createTime){
		this.createTime = createTime;
	}

	public Date getCreateTime(){
		return this.createTime;
	}

	@Override
	public String toString (){
		return "消息ID:"+(messageId == null ? "空" : messageId)+"，发送人ID(系统消息为空):"+(sendUserId == null ? "空" : sendUserId)+"，接收人ID:"+(receiveUserId == null ? "空" : receiveUserId)+"，消息类型：0系统 1点赞 2收藏 3评论 4投币等:"+(messageType == null ? "空" : messageType)+"，关联的视频ID(如果有):"+(videoId == null ? "空" : videoId)+"，扩展信息(JSON格式，存回复的具体内容、审核原因等):"+(extendJson == null ? "空" : extendJson)+"，阅读状态：0未读，1已读:"+(readType == null ? "空" : readType)+"，创建时间:"+(createTime == null ? "空" : DateUtil.format(createTime, DateTimePatternEnum.YYYY_MM_DD_HH_MM_SS.getPattern()));
	}
}
