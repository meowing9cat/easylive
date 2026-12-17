package com.easylive.service.impl;

import com.easylive.api.consumer.UserInfoClient;
import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.enums.AllowCommentEnum;
import com.easylive.entity.enums.CommentOrderTypeEnum;
import com.easylive.entity.enums.CommentTopTypeEnum;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.po.VideoComment;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.VideoCommentQuery;
import com.easylive.mappers.VideoCommentMapper;
import com.easylive.service.VideoCommentService;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * 视频评论表 业务接口实现
 */
@Service("videoCommentService")
public class VideoCommentServiceImpl implements VideoCommentService {

	@Resource
	private VideoCommentMapper<VideoComment, VideoCommentQuery> videoCommentMapper;

	@Resource
	private VideoClient videoClient;

	@Resource
	private UserInfoClient userInfoClient;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoComment> findListByParam(VideoCommentQuery param) {
		return this.videoCommentMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoCommentQuery param) {
		return this.videoCommentMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoComment> findListByPage(VideoCommentQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoComment> list = this.findListByParam(param);
		PaginationResultVO<VideoComment> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoComment bean) {
		return this.videoCommentMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoComment> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoCommentMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoComment> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoCommentMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoComment bean, VideoCommentQuery param) {
		StringTools.checkParam(param);
		return this.videoCommentMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoCommentQuery param) {
		StringTools.checkParam(param);
		return this.videoCommentMapper.deleteByParam(param);
	}

	/**
	 * 根据CommentId获取对象
	 */
	@Override
	public VideoComment getVideoCommentByCommentId(Integer commentId) {
		return this.videoCommentMapper.selectByCommentId(commentId);
	}

	/**
	 * 根据CommentId修改
	 */
	@Override
	public Integer updateVideoCommentByCommentId(VideoComment bean, Integer commentId) {
		return this.videoCommentMapper.updateByCommentId(bean, commentId);
	}

	/**
	 * 根据CommentId删除
	 */
	@Override
	public Integer deleteVideoCommentByCommentId(Integer commentId) {
		return this.videoCommentMapper.deleteByCommentId(commentId);
	}

	/**
	 * 发送评论（分布式事务：interact 评论入库 + 一级评论时 web 视频评论数 x=x+1）
	 * 1、视频归属 web，走内部接口查正式表，检查视频是否存在、是否允许发评论；
	 * 2、replyCommentId 为空是一级评论（pCommentId=0、replyUserId 为空）；
	 *    否则根据 replyCommentId 查询回复对象，检查它是否是当前视频下的评论，
	 *    replyUserId 是回复对象的评论作者，回复对象是一级评论时 pCommentId 就是 replyCommentId，
	 *    否则 pCommentId 是回复对象评论的 pCommentId；
	 * 3、填写其它字段入库：videoUserId 取视频 up 主，topType=0，postTime=当前时间，点赞/点踩数=0；
	 * 4、一级评论增加视频评论数量一个（web 数据库层面 x=x+1）。
	 */
	@Override
	@GlobalTransactional
	public void postComment(String userId, String videoId, Integer replyCommentId, String content, String imgPath) {
		// 1、视频信息校验：正式表没有该视频说明参数有问题（或视频未发布）
		VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
		if (videoInfo == null) {
			// 可能是直接调接口引起的参数错误，不给出详细提示
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 不允许发评论
		if (AllowCommentEnum.YES != AllowCommentEnum.getByAllowComment(videoInfo.getAllowComment())) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、回复对象处理
		Integer pCommentId = 0;
		String replyUserId = null;
		if (replyCommentId != null) {
			VideoComment replyComment = this.getVideoCommentByCommentId(replyCommentId);
			if (replyComment == null) {
				throw new BusinessException(ResponseCodeEnum.CODE_600);
			}
			// 回复对象必须是当前视频下的评论
			if (!videoId.equals(replyComment.getVideoId())) {
				throw new BusinessException(ResponseCodeEnum.CODE_600);
			}
			// 被回复人是回复对象评论的作者
			replyUserId = replyComment.getUserId();
			// 回复的是一级评论：pCommentId 就是回复的评论；否则 pCommentId 是回复对象所属的一级评论
			if (replyComment.getpCommentId() == null || replyComment.getpCommentId() == 0) {
				pCommentId = replyCommentId;
			} else {
				pCommentId = replyComment.getpCommentId();
			}
		}
		// 3、入库
		VideoComment videoComment = new VideoComment();
		videoComment.setVideoId(videoId);
		videoComment.setVideoUserId(videoInfo.getUserId());
		videoComment.setpCommentId(pCommentId);
		videoComment.setUserId(userId);
		videoComment.setReplyUserId(replyUserId);
		videoComment.setContent(content);
		videoComment.setImgPath(imgPath);
		videoComment.setTopType(CommentTopTypeEnum.NO.getTopType());
		videoComment.setPostTime(new Date());
		videoComment.setLikeCount(0);
		videoComment.setHateCount(0);
		this.add(videoComment);
		// 4、一级评论：视频评论数 +1（web 正式表，数据库层面 x=x+1）
		if (replyCommentId == null) {
			videoClient.updateCommentCount(videoId, 1);
		}
	}

	/**
	 * 加载一级评论分页：先查唯一置顶的评论（每个分页都带上），再分页查未置顶的评论，
	 * 未置顶评论按排序类型排序（最新按 postTime 降序，最热按 likeCount 降序），
	 * 最后批量补充评论用户的昵称、头像
	 */
	@Override
	public PaginationResultVO<VideoComment> loadComment(String videoId, Integer pageNo, Integer pageSize, Integer orderType) {
		// 1、唯一置顶的一级评论（不做分页，保证每个分页都看得到）
		VideoCommentQuery topQuery = new VideoCommentQuery();
		topQuery.setVideoId(videoId);
		topQuery.setpCommentId(0);
		topQuery.setTopType(CommentTopTypeEnum.YES.getTopType());
		List<VideoComment> topCommentList = this.findListByParam(topQuery);
		VideoComment topComment = topCommentList.isEmpty() ? null : topCommentList.get(0);

		// 2、未置顶的一级评论分页查询
		CommentOrderTypeEnum orderTypeEnum = CommentOrderTypeEnum.getByOrderType(orderType);
		if (orderTypeEnum == null) {
			orderTypeEnum = CommentOrderTypeEnum.NEW;
		}
		VideoCommentQuery commentQuery = new VideoCommentQuery();
		commentQuery.setVideoId(videoId);
		commentQuery.setpCommentId(0);
		commentQuery.setTopType(CommentTopTypeEnum.NO.getTopType());
		commentQuery.setOrderBy(orderTypeEnum.getOrderBy());
		int count = this.findCountByParam(commentQuery);
		int pageSizeValue = pageSize == null ? PageSize.SIZE15.getSize() : pageSize;
		SimplePage page = new SimplePage(pageNo, count, pageSizeValue);
		commentQuery.setSimplePage(page);
		List<VideoComment> commentList = this.findListByParam(commentQuery);

		// 3、置顶评论 + 当前页未置顶评论，批量补充用户信息
		List<VideoComment> resultList = new ArrayList<>();
		if (topComment != null) {
			resultList.add(topComment);
		}
		resultList.addAll(commentList);
		fillUserInfo(resultList);
		return new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), resultList);
	}

	/**
	 * 获取一级评论下的评论：按发布时间升序，批量补充评论用户的昵称、头像
	 */
	@Override
	public List<VideoComment> loadChildComment(Integer pCommentId) {
		VideoCommentQuery commentQuery = new VideoCommentQuery();
		commentQuery.setpCommentId(pCommentId);
		commentQuery.setOrderBy("v.post_time asc");
		List<VideoComment> commentList = this.findListByParam(commentQuery);
		fillUserInfo(commentList);
		return commentList;
	}

	/**
	 * 置顶评论（事务）：只有视频 up 主可以置顶，只有一级评论可以置顶，
	 * 先把原有 topType=1 的评论改成 0，再把当前评论改成 1
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void pinComment(String userId, Integer commentId) {
		VideoComment videoComment = this.getVideoCommentByCommentId(commentId);
		if (videoComment == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 只有一级评论可以置顶
		if (videoComment.getpCommentId() == null || videoComment.getpCommentId() != 0) {
			throw new BusinessException("只能置顶一级评论");
		}
		// 只有视频发布者（up 主）可以置顶
		if (!userId.equals(videoComment.getVideoUserId())) {
			throw new BusinessException("无权置顶该评论");
		}
		// 原有置顶评论取消置顶
		VideoCommentQuery oldTopQuery = new VideoCommentQuery();
		oldTopQuery.setVideoId(videoComment.getVideoId());
		oldTopQuery.setpCommentId(0);
		oldTopQuery.setTopType(CommentTopTypeEnum.YES.getTopType());
		VideoComment cancelTopBean = new VideoComment();
		cancelTopBean.setTopType(CommentTopTypeEnum.NO.getTopType());
		this.updateByParam(cancelTopBean, oldTopQuery);
		// 当前评论置顶
		VideoComment topBean = new VideoComment();
		topBean.setTopType(CommentTopTypeEnum.YES.getTopType());
		this.updateVideoCommentByCommentId(topBean, commentId);
	}

	/**
	 * 取消置顶评论（事务）：只有视频 up 主可以取消置顶
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void unpinComment(String userId, Integer commentId) {
		VideoComment videoComment = this.getVideoCommentByCommentId(commentId);
		if (videoComment == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 只有视频发布者（up 主）可以取消置顶
		if (!userId.equals(videoComment.getVideoUserId())) {
			throw new BusinessException("无权取消置顶该评论");
		}
		VideoComment updateBean = new VideoComment();
		updateBean.setTopType(CommentTopTypeEnum.NO.getTopType());
		this.updateVideoCommentByCommentId(updateBean, commentId);
	}

	/**
	 * 删除评论（分布式事务）：视频 up 主或评论发布者可以删除；
	 * 一级评论还要删除全部子评论，并减少视频评论数一个（web 数据库层面 x=x-1）
	 */
	@Override
	@GlobalTransactional
	public void delComment(String userId, Integer commentId) {
		VideoComment videoComment = this.getVideoCommentByCommentId(commentId);
		if (videoComment == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 只有视频 up 主或评论发布者可以删除
		if (!userId.equals(videoComment.getVideoUserId()) && !userId.equals(videoComment.getUserId())) {
			throw new BusinessException("无权删除该评论");
		}
		// 删除当前评论
		this.deleteVideoCommentByCommentId(commentId);
		// 一级评论：删除所有子评论，减少视频评论数一个
		if (videoComment.getpCommentId() == null || videoComment.getpCommentId() == 0) {
			VideoCommentQuery childQuery = new VideoCommentQuery();
			childQuery.setpCommentId(commentId);
			this.deleteByParam(childQuery);
			videoClient.updateCommentCount(videoComment.getVideoId(), -1);
		}
	}

	/**
	 * 评论点赞数原子变化（数据库层面 x=x+n）
	 */
	@Override
	public Integer updateLikeCount(Integer commentId, Integer count) {
		return this.videoCommentMapper.updateLikeCount(commentId, count);
	}

	/**
	 * 评论点踩数原子变化（数据库层面 x=x+n）
	 */
	@Override
	public Integer updateHateCount(Integer commentId, Integer count) {
		return this.videoCommentMapper.updateHateCount(commentId, count);
	}

	/**
	 * 批量补充评论用户的昵称、头像（用户数据归属 web，走内部接口批量查询）
	 */
	private void fillUserInfo(List<VideoComment> commentList) {
		if (commentList == null || commentList.isEmpty()) {
			return;
		}
		Set<String> userIdSet = new HashSet<>();
		for (VideoComment videoComment : commentList) {
			if (!StringTools.isEmpty(videoComment.getUserId())) {
				userIdSet.add(videoComment.getUserId());
			}
		}
		if (userIdSet.isEmpty()) {
			return;
		}
		List<UserInfo> userInfoList = userInfoClient.getUserInfoByUserIdList(new ArrayList<>(userIdSet));
		if (userInfoList == null || userInfoList.isEmpty()) {
			return;
		}
		Map<String, UserInfo> userInfoMap = new HashMap<>();
		for (UserInfo userInfo : userInfoList) {
			userInfoMap.put(userInfo.getUserId(), userInfo);
		}
		for (VideoComment videoComment : commentList) {
			UserInfo userInfo = userInfoMap.get(videoComment.getUserId());
			if (userInfo != null) {
				videoComment.setNickName(userInfo.getNickName());
				videoComment.setAvatar(userInfo.getAvatar());
			}
		}
	}
}