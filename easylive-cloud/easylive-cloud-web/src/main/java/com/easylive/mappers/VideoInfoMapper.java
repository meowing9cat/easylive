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
	 * 播放量 +1（只按视频ID更新正式表，正式表还没有该视频时更新0行）
	 */
	 Integer updatePlayCount(@Param("videoId") String videoId);


}
