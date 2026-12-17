package com.easylive.mappers;

import org.apache.ibatis.annotations.Param;

/**
 * 视频评论表 数据库操作接口
 */
public interface VideoCommentMapper<T,P> extends BaseMapper<T,P> {

	/**
	 * 根据CommentId更新
	 */
	 Integer updateByCommentId(@Param("bean") T t,@Param("commentId") Integer commentId);


	/**
	 * 根据CommentId删除
	 */
	 Integer deleteByCommentId(@Param("commentId") Integer commentId);


	/**
	 * 根据CommentId获取对象
	 */
	 T selectByCommentId(@Param("commentId") Integer commentId);


	/**
	 * 评论点赞数变化（数据库层面 x=x+n，count 为变化数量，点赞传正数、取消点赞传负数）
	 */
	 Integer updateLikeCount(@Param("commentId") Integer commentId, @Param("count") Integer count);


	/**
	 * 评论点踩数变化（数据库层面 x=x+n，count 为变化数量，点踩传正数、取消点踩传负数）
	 */
	 Integer updateHateCount(@Param("commentId") Integer commentId, @Param("count") Integer count);


}
