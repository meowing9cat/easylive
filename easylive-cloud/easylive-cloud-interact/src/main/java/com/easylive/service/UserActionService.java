package com.easylive.service;

import com.easylive.entity.dto.UserActionStatusDto;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.UserAction;
import com.easylive.entity.query.UserActionQuery;

import java.util.List;


/**
 * 用户行为表(点赞、投币、收藏) 业务接口
 */
public interface UserActionService {

	/**
	 * 根据条件查询列表
	 */
	List<UserAction> findListByParam(UserActionQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(UserActionQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<UserAction> findListByPage(UserActionQuery param);

	/**
	 * 新增
	 */
	Integer add(UserAction bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<UserAction> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<UserAction> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(UserAction bean,UserActionQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(UserActionQuery param);

	/**
	 * 根据ActionId查询对象
	 */
	UserAction getUserActionByActionId(Integer actionId);


	/**
	 * 根据ActionId修改
	 */
	Integer updateUserActionByActionId(UserAction bean,Integer actionId);


	/**
	 * 根据ActionId删除
	 */
	Integer deleteUserActionByActionId(Integer actionId);


	/**
	 * 根据VideoIdAndCommentIdAndActionTypeAndUserId查询对象
	 */
	UserAction getUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(String videoId,Integer commentId,Integer actionType,String userId);


	/**
	 * 根据VideoIdAndCommentIdAndActionTypeAndUserId修改
	 */
	Integer updateUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(UserAction bean,String videoId,Integer commentId,Integer actionType,String userId);


	/**
	 * 根据VideoIdAndCommentIdAndActionTypeAndUserId删除
	 */
	Integer deleteUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(String videoId,Integer commentId,Integer actionType,String userId);

	/**
	 * 查询用户对视频的操作状态（是否点赞、投币、收藏），没有记录的为 false
	 *
	 * @param userId  用户ID
	 * @param videoId 视频ID
	 */
	UserActionStatusDto getUserActionStatus(String userId, String videoId);

	/**
	 * 评论点赞（分布式事务）：已点赞则取消点赞并减少评论点赞数并结束；
	 * 已点踩则取消点踩并减少评论点踩数；之后入库点赞记录并增加评论点赞数
	 *
	 * @param userId    当前登录用户ID
	 * @param commentId 评论ID
	 */
	void doCommentLike(String userId, Integer commentId);

	/**
	 * 评论点踩（分布式事务）：已点踩则取消点踩并减少评论点踩数并结束；
	 * 已点赞则取消点赞并减少评论点赞数；之后入库点踩记录并增加评论点踩数
	 *
	 * @param userId    当前登录用户ID
	 * @param commentId 评论ID
	 */
	void doCommentHate(String userId, Integer commentId);

	/**
	 * 视频点赞（分布式事务）：已点赞则取消点赞并减少视频点赞数并结束；
	 * 否则入库点赞记录并增加视频点赞数
	 *
	 * @param userId  当前登录用户ID
	 * @param videoId 视频ID
	 */
	void doVideoLike(String userId, String videoId);

	/**
	 * 视频收藏（分布式事务）：已收藏则取消收藏并减少视频收藏数并结束；
	 * 否则入库收藏记录并增加视频收藏数
	 *
	 * @param userId  当前登录用户ID
	 * @param videoId 视频ID
	 */
	void doVideoCollect(String userId, String videoId);

	/**
	 * 视频投币（分布式事务）：已投币则直接结束；否则扣减当前用户硬币（硬币不足报错）、
	 * 增加视频 up 主硬币，入库投币记录并增加视频投币数
	 *
	 * @param userId      当前登录用户ID
	 * @param videoId     视频ID
	 * @param actionCount 投币数量（1~2）
	 */
	void doVideoCoin(String userId, String videoId, Integer actionCount);

}