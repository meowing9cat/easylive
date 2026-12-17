package com.easylive.service.impl;

import com.easylive.api.consumer.UserInfoClient;
import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.dto.UserActionStatusDto;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.enums.UserActionTypeEnum;
import com.easylive.entity.po.UserAction;
import com.easylive.entity.po.VideoComment;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.UserActionQuery;
import com.easylive.entity.query.SimplePage;
import com.easylive.mappers.UserActionMapper;
import com.easylive.service.UserActionService;
import com.easylive.service.VideoCommentService;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 用户行为表(点赞、投币、收藏) 业务接口实现
 */
@Service("userActionService")
public class UserActionServiceImpl implements UserActionService {

	@Resource
	private UserActionMapper<UserAction, UserActionQuery> userActionMapper;

	@Resource
	private VideoClient videoClient;

	@Resource
	private UserInfoClient userInfoClient;

	@Resource
	private VideoCommentService videoCommentService;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserAction> findListByParam(UserActionQuery param) {
		return this.userActionMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserActionQuery param) {
		return this.userActionMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserAction> findListByPage(UserActionQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserAction> list = this.findListByParam(param);
		PaginationResultVO<UserAction> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserAction bean) {
		return this.userActionMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserAction> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userActionMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserAction> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userActionMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserAction bean, UserActionQuery param) {
		StringTools.checkParam(param);
		return this.userActionMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserActionQuery param) {
		StringTools.checkParam(param);
		return this.userActionMapper.deleteByParam(param);
	}

	/**
	 * 根据ActionId获取对象
	 */
	@Override
	public UserAction getUserActionByActionId(Integer actionId) {
		return this.userActionMapper.selectByActionId(actionId);
	}

	/**
	 * 根据ActionId修改
	 */
	@Override
	public Integer updateUserActionByActionId(UserAction bean, Integer actionId) {
		return this.userActionMapper.updateByActionId(bean, actionId);
	}

	/**
	 * 根据ActionId删除
	 */
	@Override
	public Integer deleteUserActionByActionId(Integer actionId) {
		return this.userActionMapper.deleteByActionId(actionId);
	}

	/**
	 * 根据VideoIdAndCommentIdAndActionTypeAndUserId获取对象
	 */
	@Override
	public UserAction getUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(String videoId, Integer commentId, Integer actionType, String userId) {
		return this.userActionMapper.selectByVideoIdAndCommentIdAndActionTypeAndUserId(videoId, commentId, actionType, userId);
	}

	/**
	 * 根据VideoIdAndCommentIdAndActionTypeAndUserId修改
	 */
	@Override
	public Integer updateUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(UserAction bean, String videoId, Integer commentId, Integer actionType, String userId) {
		return this.userActionMapper.updateByVideoIdAndCommentIdAndActionTypeAndUserId(bean, videoId, commentId, actionType, userId);
	}

	/**
	 * 根据VideoIdAndCommentIdAndActionTypeAndUserId删除
	 */
	@Override
	public Integer deleteUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(String videoId, Integer commentId, Integer actionType, String userId) {
		return this.userActionMapper.deleteByVideoIdAndCommentIdAndActionTypeAndUserId(videoId, commentId, actionType, userId);
	}

	/**
	 * 查询用户对视频的操作状态：一次查出该用户对该视频的全部视频行为，再按行为类型置位
	 */
	@Override
	public UserActionStatusDto getUserActionStatus(String userId, String videoId) {
		UserActionStatusDto result = new UserActionStatusDto();
		result.setUserId(userId);
		result.setVideoId(videoId);
		result.setLiked(false);
		result.setCoined(false);
		result.setCollected(false);
		UserActionQuery query = new UserActionQuery();
		query.setVideoId(videoId);
		query.setUserId(userId);
		// comment_id 为 0 表示操作的是视频本身（评论的点赞、点踩是另一批记录）
		query.setCommentId(0);
		List<UserAction> actionList = this.findListByParam(query);
		for (UserAction userAction : actionList) {
			UserActionTypeEnum actionTypeEnum = UserActionTypeEnum.getByActionType(userAction.getActionType());
			if (UserActionTypeEnum.VIDEO_LIKE == actionTypeEnum) {
				result.setLiked(true);
			} else if (UserActionTypeEnum.VIDEO_COIN == actionTypeEnum) {
				result.setCoined(true);
			} else if (UserActionTypeEnum.VIDEO_COLLECT == actionTypeEnum) {
				result.setCollected(true);
			}
		}
		return result;
	}

	/**
	 * 评论点赞（事务）：已点赞则取消点赞并减少评论点赞数并结束；
	 * 已点踩则取消点踩并减少评论点踩数；之后入库点赞记录并增加评论点赞数
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void doCommentLike(String userId, Integer commentId) {
		// 1、评论校验（评论归属 interact，直接查本服务表）
		VideoComment videoComment = videoCommentService.getVideoCommentByCommentId(commentId);
		if (videoComment == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、查询当前用户对该评论的点赞、点踩记录
		List<UserAction> actionList = this.findCommentActionList(videoComment.getVideoId(), commentId, userId);
		UserAction likeAction = null;
		UserAction hateAction = null;
		for (UserAction userAction : actionList) {
			UserActionTypeEnum actionTypeEnum = UserActionTypeEnum.getByActionType(userAction.getActionType());
			if (UserActionTypeEnum.COMMENT_LIKE == actionTypeEnum) {
				likeAction = userAction;
			} else if (UserActionTypeEnum.COMMENT_HATE == actionTypeEnum) {
				hateAction = userAction;
			}
		}
		// 已点赞：取消点赞并减少评论点赞数，结束
		if (likeAction != null) {
			this.deleteUserActionByActionId(likeAction.getActionId());
			videoCommentService.updateLikeCount(commentId, -1);
			return;
		}
		// 已点踩：取消点踩并减少评论点踩数
		if (hateAction != null) {
			this.deleteUserActionByActionId(hateAction.getActionId());
			videoCommentService.updateHateCount(commentId, -1);
		}
		// 3、入库点赞记录（videoUserId 取评论上冗余的视频 up 主）
		UserAction userAction = new UserAction();
		userAction.setVideoId(videoComment.getVideoId());
		userAction.setVideoUserId(videoComment.getVideoUserId());
		userAction.setCommentId(commentId);
		userAction.setActionType(UserActionTypeEnum.COMMENT_LIKE.getActionType());
		userAction.setActionCount(1);
		userAction.setUserId(userId);
		userAction.setActionTime(new Date());
		this.add(userAction);
		// 4、增加评论点赞数
		videoCommentService.updateLikeCount(commentId, 1);
	}

	/**
	 * 评论点踩（事务）：已点踩则取消点踩并减少评论点踩数并结束；
	 * 已点赞则取消点赞并减少评论点赞数；之后入库点踩记录并增加评论点踩数
	 */
	@Override
    @Transactional(rollbackFor = Exception.class)
	public void doCommentHate(String userId, Integer commentId) {
		// 1、评论校验
		VideoComment videoComment = videoCommentService.getVideoCommentByCommentId(commentId);
		if (videoComment == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、查询当前用户对该评论的点赞、点踩记录
		List<UserAction> actionList = this.findCommentActionList(videoComment.getVideoId(), commentId, userId);
		UserAction likeAction = null;
		UserAction hateAction = null;
		for (UserAction userAction : actionList) {
			UserActionTypeEnum actionTypeEnum = UserActionTypeEnum.getByActionType(userAction.getActionType());
			if (UserActionTypeEnum.COMMENT_LIKE == actionTypeEnum) {
				likeAction = userAction;
			} else if (UserActionTypeEnum.COMMENT_HATE == actionTypeEnum) {
				hateAction = userAction;
			}
		}
		// 已点踩：取消点踩并减少评论点踩数，结束
		if (hateAction != null) {
			this.deleteUserActionByActionId(hateAction.getActionId());
			videoCommentService.updateHateCount(commentId, -1);
			return;
		}
		// 已点赞：取消点赞并减少评论点赞数
		if (likeAction != null) {
			this.deleteUserActionByActionId(likeAction.getActionId());
			videoCommentService.updateLikeCount(commentId, -1);
		}
		// 3、入库点踩记录（videoUserId 取评论上冗余的视频 up 主）
		UserAction userAction = new UserAction();
		userAction.setVideoId(videoComment.getVideoId());
		userAction.setVideoUserId(videoComment.getVideoUserId());
		userAction.setCommentId(commentId);
		userAction.setActionType(UserActionTypeEnum.COMMENT_HATE.getActionType());
		userAction.setActionCount(1);
		userAction.setUserId(userId);
		userAction.setActionTime(new Date());
		this.add(userAction);
		// 4、增加评论点踩数
		videoCommentService.updateHateCount(commentId, 1);
	}

	/**
	 * 视频点赞（分布式事务）：已点赞则取消点赞并减少视频点赞数并结束；
	 * 否则入库点赞记录并增加视频点赞数
	 */
	@Override
	@GlobalTransactional
	public void doVideoLike(String userId, String videoId) {
		// 1、视频校验（视频归属 web，走内部接口查正式表）
		VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
		if (videoInfo == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、查询点赞记录（commentId=0 表示操作的是视频本身）
		Integer actionType = UserActionTypeEnum.VIDEO_LIKE.getActionType();
		UserAction likeAction = this.getUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(videoId, 0, actionType, userId);
		// 已点赞：取消点赞并减少视频点赞数，结束
		if (likeAction != null) {
			this.deleteUserActionByActionId(likeAction.getActionId());
			videoClient.updateLikeCount(videoId, -1);
			return;
		}
		// 3、入库点赞记录
		UserAction userAction = new UserAction();
		userAction.setVideoId(videoId);
		userAction.setVideoUserId(videoInfo.getUserId());
		userAction.setCommentId(0);
		userAction.setActionType(actionType);
		userAction.setActionCount(1);
		userAction.setUserId(userId);
		userAction.setActionTime(new Date());
		this.add(userAction);
		// 4、增加视频点赞数（web 正式表，数据库层面 x=x+1）
		videoClient.updateLikeCount(videoId, 1);
	}

	/**
	 * 视频收藏（分布式事务）：已收藏则取消收藏并减少视频收藏数并结束；
	 * 否则入库收藏记录并增加视频收藏数
	 */
	@Override
	@GlobalTransactional
	public void doVideoCollect(String userId, String videoId) {
		// 1、视频校验（视频归属 web，走内部接口查正式表）
		VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
		if (videoInfo == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、查询收藏记录（commentId=0 表示操作的是视频本身）
		Integer actionType = UserActionTypeEnum.VIDEO_COLLECT.getActionType();
		UserAction collectAction = this.getUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(videoId, 0, actionType, userId);
		// 已收藏：取消收藏并减少视频收藏数，结束
		if (collectAction != null) {
			this.deleteUserActionByActionId(collectAction.getActionId());
			videoClient.updateCollectCount(videoId, -1);
			return;
		}
		// 3、入库收藏记录
		UserAction userAction = new UserAction();
		userAction.setVideoId(videoId);
		userAction.setVideoUserId(videoInfo.getUserId());
		userAction.setCommentId(0);
		userAction.setActionType(actionType);
		userAction.setActionCount(1);
		userAction.setUserId(userId);
		userAction.setActionTime(new Date());
		this.add(userAction);
		// 4、增加视频收藏数（web 正式表，数据库层面 x=x+1）
		videoClient.updateCollectCount(videoId, 1);
	}

	/**
	 * 视频投币（分布式事务）：已投币则直接结束；否则扣减当前用户硬币（硬币不足报错）、
	 * 增加视频 up 主硬币，入库投币记录并增加视频投币数
	 */
	@Override
	@GlobalTransactional
	public void doVideoCoin(String userId, String videoId, Integer actionCount) {
		// 1、参数校验：投币数量只允许 1~2
		if (actionCount == null || actionCount < 1 || actionCount > 2) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、视频校验（视频归属 web，走内部接口查正式表）
		VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
		if (videoInfo == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 3、已有投币记录：投币不能重复，直接结束
		Integer actionType = UserActionTypeEnum.VIDEO_COIN.getActionType();
		UserAction coinAction = this.getUserActionByVideoIdAndCommentIdAndActionTypeAndUserId(videoId, 0, actionType, userId);
		if (coinAction != null) {
            throw new BusinessException("已经投过币了");
		}
		// 4、扣减当前用户硬币：更新0行说明硬币不足（web 侧限制更新后硬币不能为负数），报错回滚事务
		Integer updateCount = userInfoClient.updateCoinCount(userId, -actionCount);
		if (updateCount == null || updateCount <= 0) {
			throw new BusinessException("硬币不足");
		}
		// 5、增加视频 up 主硬币
		userInfoClient.updateCoinCount(videoInfo.getUserId(), actionCount);
		// 6、入库投币记录
		UserAction userAction = new UserAction();
		userAction.setVideoId(videoId);
		userAction.setVideoUserId(videoInfo.getUserId());
		userAction.setCommentId(0);
		userAction.setActionType(actionType);
		userAction.setActionCount(actionCount);
		userAction.setUserId(userId);
		userAction.setActionTime(new Date());
		this.add(userAction);
		// 7、增加视频投币数（web 正式表，数据库层面 x=x+actionCount）
		videoClient.updateCoinCount(videoId, actionCount);
	}

	/**
	 * 查询当前用户对某条评论的点赞、点踩记录（videoId + commentId + userId 一次查出）
	 */
	private List<UserAction> findCommentActionList(String videoId, Integer commentId, String userId) {
		UserActionQuery query = new UserActionQuery();
		query.setVideoId(videoId);
		query.setCommentId(commentId);
		query.setUserId(userId);
		return this.findListByParam(query);
	}
}