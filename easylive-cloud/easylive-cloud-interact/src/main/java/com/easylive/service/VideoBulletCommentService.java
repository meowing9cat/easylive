package com.easylive.service;

import com.easylive.entity.dto.BulletCommentDto;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.VideoBulletComment;
import com.easylive.entity.query.VideoBulletCommentQuery;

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

	/**
	 * 发送弹幕（分布式事务：弹幕入库 + web 视频弹幕数 x=x+1）
	 * 视频归属 web，先走内部接口校验视频是否存在、是否允许发弹幕
	 *
	 * @param userId 发送用户ID
	 * @param partId 分P ID
	 * @param time   弹幕出现的时间(秒)
	 * @param mode   展示位置：0滚动，1顶部，2底部
	 * @param color  弹幕颜色(十六进制)
	 * @param text   弹幕内容
	 */
	void postBulletComment(String userId, String partId, Integer time, Integer mode, String color, String text);

	/**
	 * 加载分P的弹幕：视频不存在或不允许发弹幕时返回空集合，按弹幕ID升序
	 *
	 * @param partId 分P ID
	 */
	List<BulletCommentDto> loadBulletComment(String partId);

	/**
	 * 删除弹幕（分布式事务：弹幕删除 + web 视频弹幕数 x=x-1）
	 * 只能删除自己发的弹幕，或者视频 up 主删除自己视频下的弹幕
	 *
	 * @param userId          当前登录用户ID
	 * @param bulletCommentId 弹幕ID
	 */
	void delBulletComment(String userId, Integer bulletCommentId);

}