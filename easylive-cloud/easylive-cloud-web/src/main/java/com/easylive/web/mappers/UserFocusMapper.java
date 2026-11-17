package com.easylive.web.mappers;

import com.easylive.common.mappers.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户关注表 数据库操作接口
 */
public interface UserFocusMapper<T,P> extends BaseMapper<T,P> {

	/**
	 * 根据Id更新
	 */
	 Integer updateById(@Param("bean") T t,@Param("id") Integer id);


	/**
	 * 根据Id删除
	 */
	 Integer deleteById(@Param("id") Integer id);


	/**
	 * 根据Id获取对象
	 */
	 T selectById(@Param("id") Integer id);


	/**
	 * 根据FollowerUserIdAndBeFollowedUserId更新
	 */
	 Integer updateByFollowerUserIdAndBeFollowedUserId(@Param("bean") T t,@Param("followerUserId") String followerUserId,@Param("beFollowedUserId") String beFollowedUserId);


	/**
	 * 根据FollowerUserIdAndBeFollowedUserId删除
	 */
	 Integer deleteByFollowerUserIdAndBeFollowedUserId(@Param("followerUserId") String followerUserId,@Param("beFollowedUserId") String beFollowedUserId);


	/**
	 * 根据FollowerUserIdAndBeFollowedUserId获取对象
	 */
	 T selectByFollowerUserIdAndBeFollowedUserId(@Param("followerUserId") String followerUserId,@Param("beFollowedUserId") String beFollowedUserId);


}
