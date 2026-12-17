package com.easylive.service;


import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.VideoInfoQuery;

import java.util.List;


/**
 * 正式视频信息表 业务接口
 */
public interface VideoInfoService {

	/**
	 * 根据条件查询列表
	 */
	List<VideoInfo> findListByParam(VideoInfoQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(VideoInfoQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<VideoInfo> findListByPage(VideoInfoQuery param);

	/**
	 * 新增
	 */
	Integer add(VideoInfo bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<VideoInfo> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<VideoInfo> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(VideoInfo bean,VideoInfoQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(VideoInfoQuery param);

	/**
	 * 根据VideoId查询对象
	 */
	VideoInfo getVideoInfoByVideoId(String videoId);


	/**
	 * 根据VideoId修改
	 */
	Integer updateVideoInfoByVideoId(VideoInfo bean,String videoId);


	/**
	 * 根据VideoId删除
	 */
	Integer deleteVideoInfoByVideoId(String videoId);

	/**
	 * 播放量 +1（只按视频ID更新正式表，正式表还没有该视频时更新0行）
	 */
	Integer updatePlayCount(String videoId);

	/**
	 * 播放量变化（数据库层面 x=x+n，count 为变化数量，正式表还没有该视频时更新0行）
	 */
	Integer updatePlayCount(String videoId, Integer count);

	/**
	 * 弹幕数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、删除传负数）
	 */
	Integer updateBulletCommentCount(String videoId, Integer count);

	/**
	 * 评论数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、删除传负数）
	 */
	Integer updateCommentCount(String videoId, Integer count);

	/**
	 * 点赞数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、取消传负数）
	 */
	Integer updateLikeCount(String videoId, Integer count);

	/**
	 * 收藏数变化（数据库层面 x=x+n，count 为变化数量，增加传正数、取消传负数）
	 */
	Integer updateCollectCount(String videoId, Integer count);

	/**
	 * 投币数变化（数据库层面 x=x+n，count 为变化数量）
	 */
	Integer updateCoinCount(String videoId, Integer count);

	/**
	 * 审核视频稿件：更新稿件状态，审核通过时把上传表的视频信息同步到正式表，
	 * 分P信息全量替换（删掉正式表该视频的全部分P，再插入上传表的分P）
	 *
	 * @param videoId 视频ID
	 * @param status  审核结果状态（3 审核成功、4 审核失败）
	 * @param reason  审核失败原因（审核失败时通知用户用）
	 */
	void auditVideoStatus(String videoId, Integer status, String reason);

	/**
	 * 视频详情：视频不存在时抛参数异常；userId 不为空时补充该用户是否点赞、投币、收藏
	 *
	 * @param videoId 视频ID
	 * @param userId  当前登录用户ID（未登录为空）
	 */
	VideoInfo getVideoInfoDetail(String videoId, String userId);

}