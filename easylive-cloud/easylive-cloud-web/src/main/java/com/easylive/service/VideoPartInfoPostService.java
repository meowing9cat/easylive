package com.easylive.service;

import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.query.VideoPartInfoPostQuery;

import java.util.List;


/**
 * 视频分P上传表 业务接口
 */
public interface VideoPartInfoPostService {

	/**
	 * 根据条件查询列表
	 */
	List<VideoPartInfoPost> findListByParam(VideoPartInfoPostQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(VideoPartInfoPostQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<VideoPartInfoPost> findListByPage(VideoPartInfoPostQuery param);

	/**
	 * 新增
	 */
	Integer add(VideoPartInfoPost bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<VideoPartInfoPost> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<VideoPartInfoPost> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(VideoPartInfoPost bean,VideoPartInfoPostQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(VideoPartInfoPostQuery param);

	/**
	 * 根据PartId查询对象
	 */
	VideoPartInfoPost getVideoPartInfoPostByPartId(String partId);


	/**
	 * 根据PartId修改
	 */
	Integer updateVideoPartInfoPostByPartId(VideoPartInfoPost bean,String partId);


	/**
	 * 根据PartId删除
	 */
	Integer deleteVideoPartInfoPostByPartId(String partId);


	/**
	 * 根据UploadIdAndUserId查询对象
	 */
	VideoPartInfoPost getVideoPartInfoPostByUploadIdAndUserId(String uploadId,String userId);


	/**
	 * 根据UploadIdAndUserId修改
	 */
	Integer updateVideoPartInfoPostByUploadIdAndUserId(VideoPartInfoPost bean,String uploadId,String userId);


	/**
	 * 根据UploadIdAndUserId删除
	 */
	Integer deleteVideoPartInfoPostByUploadIdAndUserId(String uploadId,String userId);

	/**
	 * 根据VideoId统计分P总时长（秒）
	 */
	Integer findSumDurationByVideoId(String videoId);

}