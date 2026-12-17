package com.easylive.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 正式视频信息表 数据库操作接口
 */
public interface VideoInfoMapper<T,P> extends BaseMapper<T,P> {

	/**
	 * 根据VideoId更新
	 */
	 Integer updateByVideoId(@Param("bean") T t,@Param("videoId") String videoId);


	/**
	 * 根据VideoId删除
	 */
	 Integer deleteByVideoId(@Param("videoId") String videoId);


	/**
	 * 根据VideoId获取对象
	 */
	 T selectByVideoId(@Param("videoId") String videoId);


	/**
	 * 播放量变化（数据库层面 x=x+n，count 为变化数量；正式表还没有该视频时更新0行）
	 */
	 Integer updatePlayCount(@Param("videoId") String videoId, @Param("count") Integer count);


	/**
	 * 弹幕数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、删除传负数）
	 */
	 Integer updateBulletCommentCount(@Param("videoId") String videoId, @Param("count") Integer count);


	/**
	 * 评论数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、删除传负数）
	 */
	 Integer updateCommentCount(@Param("videoId") String videoId, @Param("count") Integer count);


	/**
	 * 点赞数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、取消传负数）
	 */
	 Integer updateLikeCount(@Param("videoId") String videoId, @Param("count") Integer count);


	/**
	 * 收藏数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、取消传负数）
	 */
	 Integer updateCollectCount(@Param("videoId") String videoId, @Param("count") Integer count);


	/**
	 * 投币数变化（数据库层面 x=x+n，count 为变化数量）
	 */
	 Integer updateCoinCount(@Param("videoId") String videoId, @Param("count") Integer count);


}
