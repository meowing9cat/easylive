package com.easylive.service;

import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.VideoComment;
import com.easylive.entity.query.VideoCommentQuery;

import java.util.List;


/**
 * 视频评论表 业务接口
 */
public interface VideoCommentService {

	/**
	 * 根据条件查询列表
	 */
	List<VideoComment> findListByParam(VideoCommentQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(VideoCommentQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<VideoComment> findListByPage(VideoCommentQuery param);

	/**
	 * 新增
	 */
	Integer add(VideoComment bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<VideoComment> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<VideoComment> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(VideoComment bean,VideoCommentQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(VideoCommentQuery param);

	/**
	 * 根据CommentId查询对象
	 */
	VideoComment getVideoCommentByCommentId(Integer commentId);


	/**
	 * 根据CommentId修改
	 */
	Integer updateVideoCommentByCommentId(VideoComment bean, Integer commentId);


	/**
	 * 根据CommentId删除
	 */
	Integer deleteVideoCommentByCommentId(Integer commentId);

	/**
	 * 发送评论（分布式事务：评论入库 + 一级评论时 web 视频评论数 x=x+1）
	 * replyCommentId 为空是一级评论（pCommentId=0、replyUserId 为空）；
	 * 否则根据 replyCommentId 查询回复对象，replyUserId 是回复对象评论的作者，
	 * 回复对象是一级评论时 pCommentId 就是 replyCommentId，否则 pCommentId 是回复对象的 pCommentId
	 *
	 * @param userId        评论发送者用户ID
	 * @param videoId       视频ID
	 * @param replyCommentId 被回复的评论ID（一级评论为空）
	 * @param content       评论内容
	 * @param imgPath       评论图片路径（多张用逗号分隔，无图片为空）
	 */
	void postComment(String userId, String videoId, Integer replyCommentId, String content, String imgPath);

	/**
	 * 加载一级评论（pCommentId=0）分页：置顶评论每个分页都带上，未置顶评论按排序类型分页，
	 * 结果中批量补充评论用户的昵称、头像
	 *
	 * @param videoId   视频ID
	 * @param pageNo    页码
	 * @param pageSize  每页数量
	 * @param orderType 排序类型：0最新（postTime 降序），1最热（likeCount 降序）
	 */
	PaginationResultVO<VideoComment> loadComment(String videoId, Integer pageNo, Integer pageSize, Integer orderType);

	/**
	 * 加载一级评论下的全部子评论，按发布时间升序，批量补充评论用户的昵称、头像
	 *
	 * @param pCommentId 一级评论ID
	 */
	List<VideoComment> loadChildComment(Integer pCommentId);

	/**
	 * 置顶评论（事务）：只有视频 up 主可以置顶，只有一级评论可以置顶，
	 * 原有置顶评论取消置顶，当前评论置顶
	 *
	 * @param userId    当前登录用户ID
	 * @param commentId 评论ID
	 */
	void pinComment(String userId, Integer commentId);

	/**
	 * 取消置顶评论（事务）：只有视频 up 主可以取消置顶
	 *
	 * @param userId    当前登录用户ID
	 * @param commentId 评论ID
	 */
	void unpinComment(String userId, Integer commentId);

	/**
	 * 删除评论（分布式事务）：视频 up 主或评论发布者可以删除；
	 * 一级评论还要删除全部子评论，并减少视频评论数一个
	 *
	 * @param userId    当前登录用户ID
	 * @param commentId 评论ID
	 */
	void delComment(String userId, Integer commentId);

	/**
	 * 评论点赞数原子变化（数据库层面 x=x+n）
	 *
	 * @param commentId 评论ID
	 * @param count     变化数量（点赞传正数，取消点赞传负数）
	 */
	Integer updateLikeCount(Integer commentId, Integer count);

	/**
	 * 评论点踩数原子变化（数据库层面 x=x+n）
	 *
	 * @param commentId 评论ID
	 * @param count     变化数量（点踩传正数，取消点踩传负数）
	 */
	Integer updateHateCount(Integer commentId, Integer count);

}