package com.easylive.common.entity.po;

import java.io.Serializable;


/**
 * 合集与视频归属关系表
 */
public class UserVideoSeriesVideo implements Serializable {


	/**
	 * 合集ID
	 */
	private Integer seriesId;

	/**
	 * 视频ID
	 */
	private String videoId;

	/**
	 * 用户ID(冗余)
	 */
	private String userId;

	/**
	 * 视频在合集内的排序号
	 */
	private Integer sort;


	public void setSeriesId(Integer seriesId){
		this.seriesId = seriesId;
	}

	public Integer getSeriesId(){
		return this.seriesId;
	}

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

	public void setSort(Integer sort){
		this.sort = sort;
	}

	public Integer getSort(){
		return this.sort;
	}

	@Override
	public String toString (){
		return "合集ID:"+(seriesId == null ? "空" : seriesId)+"，视频ID:"+(videoId == null ? "空" : videoId)+"，用户ID(冗余):"+(userId == null ? "空" : userId)+"，视频在合集内的排序号:"+(sort == null ? "空" : sort);
	}
}
