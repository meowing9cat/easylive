package com.easylive.web.mappers;

import com.easylive.common.mappers.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 视频分P信息表 数据库操作接口
 */
public interface VideoPartInfoMapper<T,P> extends BaseMapper<T,P> {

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


}
