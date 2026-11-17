package com.easylive.interact.mappers;

import com.easylive.common.mappers.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 视频弹幕表 数据库操作接口
 */
public interface VideoBulletCommentMapper<T,P> extends BaseMapper<T,P> {

	/**
	 * 根据BulletCommentId更新
	 */
	 Integer updateByBulletCommentId(@Param("bean") T t,@Param("bulletCommentId") Integer bulletCommentId);


	/**
	 * 根据BulletCommentId删除
	 */
	 Integer deleteByBulletCommentId(@Param("bulletCommentId") Integer bulletCommentId);


	/**
	 * 根据BulletCommentId获取对象
	 */
	 T selectByBulletCommentId(@Param("bulletCommentId") Integer bulletCommentId);


}
