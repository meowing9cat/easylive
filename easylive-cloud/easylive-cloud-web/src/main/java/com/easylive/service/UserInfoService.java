package com.easylive.service;


import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.query.UserInfoQuery;

import java.util.List;


/**
 * 用户信息 业务接口
 */
public interface UserInfoService {

	/**
	 * 根据条件查询列表
	 */
	List<UserInfo> findListByParam(UserInfoQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(UserInfoQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<UserInfo> findListByPage(UserInfoQuery param);

	/**
	 * 新增
	 */
	Integer add(UserInfo bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<UserInfo> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<UserInfo> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(UserInfo bean,UserInfoQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(UserInfoQuery param);

	/**
	 * 根据UserId查询对象
	 */
	UserInfo getUserInfoByUserId(String userId);


	/**
	 * 根据UserId修改
	 */
	Integer updateUserInfoByUserId(UserInfo bean,String userId);


	/**
	 * 根据UserId删除
	 */
	Integer deleteUserInfoByUserId(String userId);


	/**
	 * 根据Email查询对象
	 */
	UserInfo getUserInfoByEmail(String email);


	/**
	 * 根据Email修改
	 */
	Integer updateUserInfoByEmail(UserInfo bean,String email);


	/**
	 * 根据Email删除
	 */
	Integer deleteUserInfoByEmail(String email);


	/**
	 * 根据NickName查询对象
	 */
	UserInfo getUserInfoByNickName(String nickName);


	/**
	 * 根据NickName修改
	 */
	Integer updateUserInfoByNickName(UserInfo bean,String nickName);


	/**
	 * 根据NickName删除
	 */
	Integer deleteUserInfoByNickName(String nickName);

	/**
	 * 用户注册
	 *
	 * @param email    邮箱
	 * @param password 密码（明文）
	 * @param nickName 昵称
	 */
	void register(String email, String password, String nickName);

	/**
	 * 用户登录
	 *
	 * @param email    邮箱
	 * @param password 密码（明文）
	 * @param ip       登录IP
	 * @return 登录用户信息（含 token）
	 */
	UserInfoRedisDto login(String email, String password, String ip);

	/**
	 * 增加用户硬币（当前硬币、累计硬币同时增加）
	 *
	 * @param userId    用户ID
	 * @param coinCount 增加的硬币数
	 */
	void addCoinCount(String userId, Integer coinCount);

	/**
	 * 原子增减用户硬币：正数增加（当前硬币、累计硬币同时增加），负数减少（只减当前硬币）；
	 * 更新后当前硬币不能为负数，硬币不够时不更新
	 *
	 * @param userId    用户ID
	 * @param coinCount 硬币变化数量（增加传正数，减少传负数）
	 * @return 更新条数（0 表示没有更新，如硬币不足）
	 */
	Integer updateCoinCount(String userId, Integer coinCount);

}