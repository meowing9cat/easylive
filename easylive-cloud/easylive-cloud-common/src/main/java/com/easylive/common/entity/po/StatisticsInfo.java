package com.easylive.common.entity.po;

import java.io.Serializable;


/**
 * 数据统计表
 */
public class StatisticsInfo implements Serializable {


	/**
	 * 统计日期(如2023-11-15)
	 */
	private String statisticsDate;

	/**
	 * 用户ID(如果是全局统计，可存固定值如all)
	 */
	private String userId;

	/**
	 * 数据类型：1播放量 2粉丝数 3点赞数 4投币 5收藏 6弹幕 7评论
	 */
	private Integer dataType;

	/**
	 * 统计数量
	 */
	private Integer statisticsCount;


	public void setStatisticsDate(String statisticsDate){
		this.statisticsDate = statisticsDate;
	}

	public String getStatisticsDate(){
		return this.statisticsDate;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserId(){
		return this.userId;
	}

	public void setDataType(Integer dataType){
		this.dataType = dataType;
	}

	public Integer getDataType(){
		return this.dataType;
	}

	public void setStatisticsCount(Integer statisticsCount){
		this.statisticsCount = statisticsCount;
	}

	public Integer getStatisticsCount(){
		return this.statisticsCount;
	}

	@Override
	public String toString (){
		return "统计日期(如2023-11-15):"+(statisticsDate == null ? "空" : statisticsDate)+"，用户ID(如果是全局统计，可存固定值如all):"+(userId == null ? "空" : userId)+"，数据类型：1播放量 2粉丝数 3点赞数 4投币 5收藏 6弹幕 7评论:"+(dataType == null ? "空" : dataType)+"，统计数量:"+(statisticsCount == null ? "空" : statisticsCount);
	}
}
