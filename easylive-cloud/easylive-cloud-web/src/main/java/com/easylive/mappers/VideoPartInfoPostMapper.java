package com.easylive.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 视频分P上传表 数据库操作接口
 */
public interface VideoPartInfoPostMapper<T,P> extends BaseMapper<T,P> {

	/**
	 * 根据PartId更新
	 */
	 Integer updateByPartId(@Param("bean") T t,@Param("partId") String partId);


	/**
	 * 根据PartId删除
	 */
	 Integer deleteByPartId(@Param("partId") String partId);


	/**
	 * 根据PartId获取对象
	 */
	 T selectByPartId(@Param("partId") String partId);


	/**
	 * 根据UploadIdAndUserId更新
	 */
	 Integer updateByUploadIdAndUserId(@Param("bean") T t,@Param("uploadId") String uploadId,@Param("userId") String userId);


	/**
	 * 根据UploadIdAndUserId删除
	 */
	 Integer deleteByUploadIdAndUserId(@Param("uploadId") String uploadId,@Param("userId") String userId);


	/**
	 * 根据UploadIdAndUserId获取对象
	 */
	 T selectByUploadIdAndUserId(@Param("uploadId") String uploadId,@Param("userId") String userId);


	/**
	 * 根据VideoId统计分P总时长（秒）
	 */
	Integer selectSumDurationByVideoId(@Param("videoId") String videoId);


}
