package com.easylive.interact.service;

import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.common.entity.po.VideoBulletComment;
import com.easylive.common.entity.query.VideoBulletCommentQuery;

import java.util.List;


/**
 * 视频弹幕表 业务接口
 */
public interface VideoBulletCommentService {

	/**
	 * 根据条件查询列表
	 */
	List<VideoBulletComment> findListByParam(VideoBulletCommentQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(VideoBulletCommentQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<VideoBulletComment> findListByPage(VideoBulletCommentQuery param);

	/**
	 * 新增
	 */
	Integer add(VideoBulletComment bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<VideoBulletComment> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<VideoBulletComment> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(VideoBulletComment bean,VideoBulletCommentQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(VideoBulletCommentQuery param);

	/**
	 * 根据BulletCommentId查询对象
	 */
	VideoBulletComment getVideoBulletCommentByBulletCommentId(Integer bulletCommentId);


	/**
	 * 根据BulletCommentId修改
	 */
	Integer updateVideoBulletCommentByBulletCommentId(VideoBulletComment bean,Integer bulletCommentId);


	/**
	 * 根据BulletCommentId删除
	 */
	Integer deleteVideoBulletCommentByBulletCommentId(Integer bulletCommentId);

}