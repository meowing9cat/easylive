package com.easylive.common.entity.query;


/**
 * 用户关注表参数
 */
public class UserFocusQuery extends BaseParam {


	/**
	 * 自增ID
	 */
	private Integer id;

	/**
	 * 关注者(粉丝)ID
	 */
	private String followerUserId;

	private String followerUserIdFuzzy;

	/**
	 * 被关注者(UP主)ID
	 */
	private String beFollowedUserId;

	private String beFollowedUserIdFuzzy;

	/**
	 * 关注时间
	 */
	private String focusTime;

	private String focusTimeStart;

	private String focusTimeEnd;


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

	public void setFollowerUserIdFuzzy(String followerUserIdFuzzy){
		this.followerUserIdFuzzy = followerUserIdFuzzy;
	}

	public String getFollowerUserIdFuzzy(){
		return this.followerUserIdFuzzy;
	}

	public void setBeFollowedUserId(String beFollowedUserId){
		this.beFollowedUserId = beFollowedUserId;
	}

	public String getBeFollowedUserId(){
		return this.beFollowedUserId;
	}

	public void setBeFollowedUserIdFuzzy(String beFollowedUserIdFuzzy){
		this.beFollowedUserIdFuzzy = beFollowedUserIdFuzzy;
	}

	public String getBeFollowedUserIdFuzzy(){
		return this.beFollowedUserIdFuzzy;
	}

	public void setFocusTime(String focusTime){
		this.focusTime = focusTime;
	}

	public String getFocusTime(){
		return this.focusTime;
	}

	public void setFocusTimeStart(String focusTimeStart){
		this.focusTimeStart = focusTimeStart;
	}

	public String getFocusTimeStart(){
		return this.focusTimeStart;
	}
	public void setFocusTimeEnd(String focusTimeEnd){
		this.focusTimeEnd = focusTimeEnd;
	}

	public String getFocusTimeEnd(){
		return this.focusTimeEnd;
	}

}
