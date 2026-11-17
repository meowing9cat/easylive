package com.easylive.common.entity.query;



/**
 * 数据统计表参数
 */
public class StatisticsInfoQuery extends BaseParam {


	/**
	 * 统计日期(如2023-11-15)
	 */
	private String statisticsDate;

	private String statisticsDateFuzzy;

	/**
	 * 用户ID(如果是全局统计，可存固定值如all)
	 */
	private String userId;

	private String userIdFuzzy;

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

	public void setStatisticsDateFuzzy(String statisticsDateFuzzy){
		this.statisticsDateFuzzy = statisticsDateFuzzy;
	}

	public String getStatisticsDateFuzzy(){
		return this.statisticsDateFuzzy;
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

}
