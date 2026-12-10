package com.easylive.service;

import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.entity.po.UserMessage;
import com.easylive.entity.query.UserMessageQuery;

import java.util.List;


/**
 * 用户消息表 业务接口
 */
public interface UserMessageService {

	/**
	 * 根据条件查询列表
	 */
	List<UserMessage> findListByParam(UserMessageQuery param);

	/**
	 * 根据条件查询列表
	 */
	Integer findCountByParam(UserMessageQuery param);

	/**
	 * 分页查询
	 */
	PaginationResultVO<UserMessage> findListByPage(UserMessageQuery param);

	/**
	 * 新增
	 */
	Integer add(UserMessage bean);

	/**
	 * 批量新增
	 */
	Integer addBatch(List<UserMessage> listBean);

	/**
	 * 批量新增/修改
	 */
	Integer addOrUpdateBatch(List<UserMessage> listBean);

	/**
	 * 多条件更新
	 */
	Integer updateByParam(UserMessage bean,UserMessageQuery param);

	/**
	 * 多条件删除
	 */
	Integer deleteByParam(UserMessageQuery param);

	/**
	 * 根据MessageId查询对象
	 */
	UserMessage getUserMessageByMessageId(Integer messageId);


	/**
	 * 根据MessageId修改
	 */
	Integer updateUserMessageByMessageId(UserMessage bean,Integer messageId);


	/**
	 * 根据MessageId删除
	 */
	Integer deleteUserMessageByMessageId(Integer messageId);

	/**
	 * 发送用户消息：校验视频、确定接收人、重复操作只发一次、写入未读消息
	 *
	 * @param sendUserId     发送人ID（管理员触发的系统消息为空）
	 * @param videoId        关联的视频ID
	 * @param messageType    消息类型（MessageTypeEnum）
	 * @param replyCommentId 被回复的评论ID（评论消息时用）
	 * @param content        评论内容（评论消息时用）
	 * @param reason         审核失败原因（系统消息时用）
	 */
	void sendUserMessage(String sendUserId, String videoId, Integer messageType, Integer replyCommentId,
						 String content, String reason);


}