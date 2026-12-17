package com.easylive.service.impl;

import com.easylive.api.consumer.InteractClient;
import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.dto.UserActionStatusDto;
import com.easylive.entity.enums.*;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.query.VideoPartInfoPostQuery;
import com.easylive.entity.query.VideoPartInfoQuery;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.CopyTools;
import com.easylive.utils.StringTools;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.VideoInfoQuery;
import com.easylive.mappers.VideoInfoMapper;
import com.easylive.service.UserInfoService;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoInfoService;
import com.easylive.service.VideoPartInfoPostService;
import com.easylive.service.VideoPartInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileSystemUtils;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 正式视频信息表 业务接口实现
 */
@Slf4j
@Service("videoInfoService")
public class VideoInfoServiceImpl implements VideoInfoService {

	@Resource
	private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;

	@Resource
	private VideoInfoPostService videoInfoPostService;

	@Resource
	private VideoPartInfoService videoPartInfoService;

	@Resource
	private VideoPartInfoPostService videoPartInfoPostService;

	@Resource
	private UserInfoService userInfoService;

	@Resource
	private RedisComponent redisComponent;

	@Resource
	private AppConfig appConfig;

	@Resource
	private InteractClient interactClient;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoInfo> findListByParam(VideoInfoQuery param) {
		return this.videoInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoInfoQuery param) {
		return this.videoInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoInfo> findListByPage(VideoInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoInfo> list = this.findListByParam(param);
		PaginationResultVO<VideoInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoInfo bean) {
		return this.videoInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoInfo bean, VideoInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据VideoId获取对象
	 */
	@Override
	public VideoInfo getVideoInfoByVideoId(String videoId) {
		return this.videoInfoMapper.selectByVideoId(videoId);
	}

	/**
	 * 根据VideoId修改
	 */
	@Override
	public Integer updateVideoInfoByVideoId(VideoInfo bean, String videoId) {
		return this.videoInfoMapper.updateByVideoId(bean, videoId);
	}

	/**
	 * 根据VideoId删除
	 */
	@Override
	public Integer deleteVideoInfoByVideoId(String videoId) {
		return this.videoInfoMapper.deleteByVideoId(videoId);
	}

	/**
	 * 播放量 +1（只按视频ID更新正式表，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updatePlayCount(String videoId) {
		return this.updatePlayCount(videoId, 1);
	}

	/**
	 * 播放量变化（数据库层面 x=x+n，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updatePlayCount(String videoId, Integer count) {
		return this.videoInfoMapper.updatePlayCount(videoId, count);
	}

	/**
	 * 弹幕数变化（数据库层面 x=x+n，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updateBulletCommentCount(String videoId, Integer count) {
		return this.videoInfoMapper.updateBulletCommentCount(videoId, count);
	}

	/**
	 * 评论数变化（数据库层面 x=x+n，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updateCommentCount(String videoId, Integer count) {
		return this.videoInfoMapper.updateCommentCount(videoId, count);
	}

	/**
	 * 点赞数变化（数据库层面 x=x+n，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updateLikeCount(String videoId, Integer count) {
		return this.videoInfoMapper.updateLikeCount(videoId, count);
	}

	/**
	 * 收藏数变化（数据库层面 x=x+n，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updateCollectCount(String videoId, Integer count) {
		return this.videoInfoMapper.updateCollectCount(videoId, count);
	}

	/**
	 * 投币数变化（数据库层面 x=x+n，正式表还没有该视频时更新0行）
	 */
	@Override
	public Integer updateCoinCount(String videoId, Integer count) {
		return this.videoInfoMapper.updateCoinCount(videoId, count);
	}

	/**
	 * 审核视频稿件：更新稿件状态，审核通过时把上传表的信息同步到正式表
	 *
	 * @param videoId 视频ID
	 * @param status  审核结果状态（3 审核成功、4 审核失败）
	 * @param reason  审核失败原因（审核失败时通知用户用）
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void auditVideoStatus(String videoId, Integer status, String reason) {
		// 1、审核状态校验：只允许审核成功、审核失败
		VideoStatusEnum statusEnum = VideoStatusEnum.getByStatus(status);
		if (VideoStatusEnum.AUDIT_PASS != statusEnum && VideoStatusEnum.AUDIT_FAIL != statusEnum) {
			throw new BusinessException(ResponseCodeEnum.CODE_600.getMsg());
		}
		// 2、稿件校验
		VideoInfoPost videoInfoPost = videoInfoPostService.getVideoInfoPostByVideoId(videoId);
		if (videoInfoPost == null) {
			throw new BusinessException("视频稿件不存在");
		}
		// 3、更新稿件状态：乐观锁，原状态必须是待审核，没更新到说明已被别人审核（回滚）
		VideoInfoPost updateBean = new VideoInfoPost();
		updateBean.setStatus(status);
		updateBean.setLastUpdateTime(new Date());
		VideoInfoPostQuery updateQuery = new VideoInfoPostQuery();
		updateQuery.setVideoId(videoId);
		updateQuery.setStatus(VideoStatusEnum.PENDING_AUDIT.getStatus());
		if (videoInfoPostService.updateByParam(updateBean, updateQuery) == 0) {
			throw new BusinessException("视频审核失败");
		}
		// 4、取出上传表分P（同步正式表用），再把分P的更新状态统一置为未更新
		VideoPartInfoPostQuery partQuery = new VideoPartInfoPostQuery();
		partQuery.setVideoId(videoId);
		List<VideoPartInfoPost> partPostList = videoPartInfoPostService.findListByParam(partQuery);
		VideoPartInfoPost partUpdateBean = new VideoPartInfoPost();
		partUpdateBean.setUpdateType(UpdateTypeEnum.NONE.getUpdateType());
		videoPartInfoPostService.updateByParam(partUpdateBean, partQuery);

		// 5、审核成功：上传表的信息同步到正式表（es 数据由 canal 监听 binlog 同步，这里不再写 es），删除被删除分P的文件目录
		if(VideoStatusEnum.AUDIT_PASS == statusEnum){
			syncVideoInfo(videoInfoPost);
			syncVideoPartInfo(videoInfoPost, partPostList);
			deleteVideoPartFile(videoId);
		}
	}

	/**
	 * 视频详情：联表查UP主信息、当前用户是否关注了UP主，
	 * 再调用 interact 补充当前用户是否点赞、投币、收藏
	 * 补充失败（interact 不可用）只记日志，操作状态按未操作返回，不影响视频详情
	 */
	@Override
	public VideoInfo getVideoInfoDetail(String videoId, String userId) {
		// 联表查UP主信息，并查当前登录用户是否关注了UP主（未登录时 currentUserId 为空，关注状态为未关注）
		VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
		videoInfoQuery.setVideoId(videoId);
		videoInfoQuery.setQueryUserInfo(true);
		videoInfoQuery.setQueryFocus(true);
		videoInfoQuery.setCurrentUserId(userId);
		List<VideoInfo> videoInfoList = this.findListByParam(videoInfoQuery);
		if (videoInfoList == null || videoInfoList.isEmpty()) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		VideoInfo videoInfo = videoInfoList.get(0);
		if (videoInfo.getFocused() == null) {
			videoInfo.setFocused(false);
		}
		// 未登录用户（userId 为空）必然没有操作记录
		videoInfo.setLiked(false);
		videoInfo.setCoined(false);
		videoInfo.setCollected(false);
		if (StringTools.isEmpty(userId)) {
			return videoInfo;
		}
		try {
			UserActionStatusDto userActionStatusDto = interactClient.getUserActionStatus(userId, videoId);
			if (userActionStatusDto == null) {
				return videoInfo;
			}
			videoInfo.setLiked(Boolean.TRUE.equals(userActionStatusDto.getLiked()));
			videoInfo.setCoined(Boolean.TRUE.equals(userActionStatusDto.getCoined()));
			videoInfo.setCollected(Boolean.TRUE.equals(userActionStatusDto.getCollected()));
		} catch (Exception e) {
			log.error("查询用户对视频的操作状态失败，videoId:{}, userId:{}", videoId, userId, e);
		}
		return videoInfo;
	}

	/**
	 * 上传表的视频信息同步到正式表：正式表没有该视频为新增，否则用上传表的重叠字段覆盖
	 */
	private void syncVideoInfo(VideoInfoPost videoInfoPost) {
		String videoId = videoInfoPost.getVideoId();
		Date now = new Date();
		// 重叠字段（名称、封面、分区、标签、简介、时长、是否允许评论/弹幕）直接复制
		VideoInfo formalVideo = CopyTools.copy(videoInfoPost, VideoInfo.class);
		formalVideo.setCreateTime(null);
		formalVideo.setLastPlayTime(null);
		formalVideo.setLastUpdateTime(now);
		if (this.getVideoInfoByVideoId(videoId) != null) {
			// 修改：只覆盖重叠字段，计数、创建时间、最后播放时间保持不变
			this.updateVideoInfoByVideoId(formalVideo, videoId);
			return;
		}
		// 新增：6 个计数从 0 开始，最后播放时间为当前时间，默认未推荐
		formalVideo.setPlayCount(0);
		formalVideo.setLikeCount(0);
		formalVideo.setCoinCount(0);
		formalVideo.setCollectCount(0);
		formalVideo.setCommentCount(0);
		formalVideo.setBulletCommentCount(0);
		formalVideo.setRecommendType(VideoRecommendTypeEnum.NOT_RECOMMEND.getRecommendType());
		formalVideo.setCreateTime(now);
		formalVideo.setLastPlayTime(now);
		this.add(formalVideo);
		// 稿件首次审核通过：按系统设置为上传用户增加硬币
		SysSettingDto sysSettingDto = redisComponent.getSysSetting();
		userInfoService.addCoinCount(videoInfoPost.getUserId(), sysSettingDto.getPostVideoCoinCount());
	}

	/**
	 * 上传表分P同步到正式表：全量替换，
	 * 把上传表的分P全部插入（名称、排序都以本次上传的稿件为准）
	 */
	private void syncVideoPartInfo(VideoInfoPost videoInfoPost, List<VideoPartInfoPost> partPostList) {
		String videoId = videoInfoPost.getVideoId();
		VideoPartInfoQuery partQuery = new VideoPartInfoQuery();
		partQuery.setVideoId(videoId);
		videoPartInfoService.deleteByParam(partQuery);
		if (partPostList.isEmpty()) {
			return;
		}
		List<VideoPartInfo> formalPartList = CopyTools.copyList(partPostList, VideoPartInfo.class);
		videoPartInfoService.addBatch(formalPartList);
	}

	/**
	 * 删除待删分P目录：本次审核删除的分P + 修改稿件时已入队的旧分P，删除后清理队列
	 * （删除失败只记日志，不影响审核结果）
	 */
	private void deleteVideoPartFile(String videoId) {
		List<String> delPartPathList = redisComponent.getDelPartList(videoId);
		for (String partPath : delPartPathList) {
			if (StringTools.isEmpty(partPath)) {
				continue;
			}
			try {
				FileSystemUtils.deleteRecursively(new File(appConfig.getProjectFolder() + partPath));
			} catch (Exception e) {
				log.error("删除分P文件失败，videoId:{}, partPath:{}", videoId, partPath, e);
			}
		}
		redisComponent.cleanDelPartList(videoId);
	}
}