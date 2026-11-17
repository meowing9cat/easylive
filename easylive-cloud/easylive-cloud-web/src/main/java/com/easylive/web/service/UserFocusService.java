package com.easylive.web.service;



import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.common.entity.po.UserFocus;
import com.easylive.common.entity.query.UserFocusQuery;

import java.util.List;


/**
 * 用户关注表 业务接口
 */
public interface UserFocusService {

	/**
	 * 根据条件查询列表
	 */
	List<UserFocus> findListByParam(UserFocusQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(UserFocusQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<UserFocus> findListByPage(UserFocusQuery param);

	/**
	 * 新增
	 */
	Integer add(UserFocus bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<UserFocus> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<UserFocus> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(UserFocus bean,UserFocusQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(UserFocusQuery param);

	/**
	 * 根据Id查询对象
	 */
	UserFocus getUserFocusById(Integer id);


	/**
	 * 根据Id修改
	 */
	Integer updateUserFocusById(UserFocus bean,Integer id);


	/**
	 * 根据Id删除
	 */
	Integer deleteUserFocusById(Integer id);


	/**
	 * 根据FollowerUserIdAndBeFollowedUserId查询对象
	 */
	UserFocus getUserFocusByFollowerUserIdAndBeFollowedUserId(String followerUserId,String beFollowedUserId);


	/**
	 * 根据FollowerUserIdAndBeFollowedUserId修改
	 */
	Integer updateUserFocusByFollowerUserIdAndBeFollowedUserId(UserFocus bean,String followerUserId,String beFollowedUserId);


	/**
	 * 根据FollowerUserIdAndBeFollowedUserId删除
	 */
	Integer deleteUserFocusByFollowerUserIdAndBeFollowedUserId(String followerUserId,String beFollowedUserId);

}