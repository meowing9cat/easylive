package com.easylive.service.impl;

import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.enums.MessageReadTypeEnum;
import com.easylive.entity.enums.MessageTypeEnum;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.po.UserMessage;
import com.easylive.entity.po.VideoComment;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.UserMessageQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.mappers.UserMessageMapper;
import com.easylive.service.UserMessageService;
import com.easylive.service.VideoCommentService;
import com.easylive.utils.JsonUtils;
import com.easylive.utils.StringTools;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 用户消息表 业务接口实现
 */
@Service("userMessageService")
public class UserMessageServiceImpl implements UserMessageService {

	@Resource
	private UserMessageMapper<UserMessage, UserMessageQuery> userMessageMapper;

	@Resource
	private VideoClient videoClient;

	@Resource
	private VideoCommentService videoCommentService;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserMessage> findListByParam(UserMessageQuery param) {
		return this.userMessageMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserMessageQuery param) {
		return this.userMessageMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserMessage> findListByPage(UserMessageQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserMessage> list = this.findListByParam(param);
		PaginationResultVO<UserMessage> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserMessage bean) {
		return this.userMessageMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserMessage> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userMessageMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserMessage> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userMessageMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserMessage bean, UserMessageQuery param) {
		StringTools.checkParam(param);
		return this.userMessageMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserMessageQuery param) {
		StringTools.checkParam(param);
		return this.userMessageMapper.deleteByParam(param);
	}

	/**
	 * 根据MessageId获取对象
	 */
	@Override
	public UserMessage getUserMessageByMessageId(Integer messageId) {
		return this.userMessageMapper.selectByMessageId(messageId);
	}

	/**
	 * 根据MessageId修改
	 */
	@Override
	public Integer updateUserMessageByMessageId(UserMessage bean, Integer messageId) {
		return this.userMessageMapper.updateByMessageId(bean, messageId);
	}

	/**
	 * 根据MessageId删除
	 */
	@Override
	public Integer deleteUserMessageByMessageId(Integer messageId) {
		return this.userMessageMapper.deleteByMessageId(messageId);
	}

	/**
	 * 发送用户消息
	 * 1、校验视频（视频归属 web，走内部接口），不存在不发消息；
	 * 2、确定接收人：评论消息是被回复评论的作者，系统/点赞/收藏/投币消息是 up 主；
	 * 3、自己对自己的操作不发消息；
	 * 4、同一发送人、同一消息类型、同一视频只发一次消息；
	 * 5、extend_json 存评论内容或审核失败原因，系统消息还多存审核状态；
	 * 6、消息默认未读。
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void sendUserMessage(String sendUserId, String videoId, Integer messageType, Integer replyCommentId,
								String content, String reason) {
		MessageTypeEnum messageTypeEnum = MessageTypeEnum.getByType(messageType);
		if (messageTypeEnum == null || StringTools.isEmpty(videoId)) {
			return;
		}
		// 1、视频信息校验：稿件表一定有该视频（审核失败的视频正式表还没有数据）
		VideoInfoPost videoInfoPost = videoClient.getVideoInfoPostByVideoId(videoId);
		if (videoInfoPost == null) {
			return;
		}
		// 2、确定接收人
		String receiveUserId;
		if (MessageTypeEnum.COMMENT == messageTypeEnum) {
			// 评论消息：接收人是被回复评论的作者
			if (replyCommentId == null) {
				return;
			}
			VideoComment videoComment = videoCommentService.getVideoCommentByCommentId(replyCommentId);
			if (videoComment == null) {
				return;
			}
			receiveUserId = videoComment.getUserId();
		} else {
			// 系统、点赞、收藏、投币消息：接收人是视频 up 主
			receiveUserId = videoInfoPost.getUserId();
		}
		// 3、对自己的操作不需要发消息
		if (StringTools.isEmpty(receiveUserId) || receiveUserId.equals(sendUserId)) {
			return;
		}
		// 4、扩展信息：系统消息存审核状态与审核失败原因，评论消息存评论内容
		Map<String, Object> extendMap = new HashMap<>();
		if (MessageTypeEnum.SYS == messageTypeEnum) {
			extendMap.put("auditStatus", videoInfoPost.getStatus());
			extendMap.put("reason", reason);
		} else if (MessageTypeEnum.COMMENT == messageTypeEnum) {
			extendMap.put("content", content);
		}
		String extendJson = extendMap.isEmpty() ? null : JsonUtils.convertObj2Json(extendMap);
		// 5、重复操作只发一次消息：发送人、消息类型、视频都相同的消息已存在就不再发送
		//    系统消息可以重复
		if (MessageTypeEnum.SYS != messageTypeEnum){
			UserMessageQuery messageQuery = new UserMessageQuery();
			messageQuery.setVideoId(videoId);
			messageQuery.setMessageType(messageType);
			messageQuery.setReceiveUserId(receiveUserId);
			messageQuery.setSendUserId(sendUserId);
			if (this.findCountByParam(messageQuery) > 0) {
				return;
			}
		}
		// 6、入库：创建时间是当前，默认未读
		UserMessage userMessage = new UserMessage();
		userMessage.setSendUserId(sendUserId);
		userMessage.setReceiveUserId(receiveUserId);
		userMessage.setMessageType(messageType);
		userMessage.setVideoId(videoId);
		userMessage.setExtendJson(extendJson);
		userMessage.setReadType(MessageReadTypeEnum.UNREAD.getReadType());
		userMessage.setCreateTime(new Date());
		this.add(userMessage);
	}
}
