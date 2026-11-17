package com.easylive.web.service;

import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.common.entity.po.VideoPartInfo;
import com.easylive.common.entity.query.VideoPartInfoQuery;

import java.util.List;


/**
 * 视频分P信息表 业务接口
 */
public interface VideoPartInfoService {

	/**
	 * 根据条件查询列表
	 */
	List<VideoPartInfo> findListByParam(VideoPartInfoQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(VideoPartInfoQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<VideoPartInfo> findListByPage(VideoPartInfoQuery param);

	/**
	 * 新增
	 */
	Integer add(VideoPartInfo bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<VideoPartInfo> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<VideoPartInfo> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(VideoPartInfo bean,VideoPartInfoQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(VideoPartInfoQuery param);

	/**
	 * 根据PartId查询对象
	 */
	VideoPartInfo getVideoPartInfoByPartId(String partId);


	/**
	 * 根据PartId修改
	 */
	Integer updateVideoPartInfoByPartId(VideoPartInfo bean,String partId);


	/**
	 * 根据PartId删除
	 */
	Integer deleteVideoPartInfoByPartId(String partId);

}