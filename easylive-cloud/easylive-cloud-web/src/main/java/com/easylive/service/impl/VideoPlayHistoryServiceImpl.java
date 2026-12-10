package com.easylive.service.impl;

import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.utils.StringTools;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.po.VideoPlayHistory;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.VideoPartInfoPostQuery;
import com.easylive.entity.query.VideoPartInfoQuery;
import com.easylive.entity.query.VideoPlayHistoryQuery;
import com.easylive.mappers.VideoPlayHistoryMapper;
import com.easylive.service.VideoPartInfoPostService;
import com.easylive.service.VideoPartInfoService;
import com.easylive.service.VideoPlayHistoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 视频播放历史表 业务接口实现
 */
@Service("videoPlayHistoryService")
public class VideoPlayHistoryServiceImpl implements VideoPlayHistoryService {

	@Resource
	private VideoPlayHistoryMapper<VideoPlayHistory, VideoPlayHistoryQuery> videoPlayHistoryMapper;

	@Resource
	private VideoPartInfoService videoPartInfoService;

	@Resource
	private VideoPartInfoPostService videoPartInfoPostService;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoPlayHistory> findListByParam(VideoPlayHistoryQuery param) {
		return this.videoPlayHistoryMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoPlayHistoryQuery param) {
		return this.videoPlayHistoryMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoPlayHistory> findListByPage(VideoPlayHistoryQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoPlayHistory> list = this.findListByParam(param);
		PaginationResultVO<VideoPlayHistory> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoPlayHistory bean) {
		return this.videoPlayHistoryMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoPlayHistory> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoPlayHistoryMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoPlayHistory> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoPlayHistoryMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoPlayHistory bean, VideoPlayHistoryQuery param) {
		StringTools.checkParam(param);
		return this.videoPlayHistoryMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoPlayHistoryQuery param) {
		StringTools.checkParam(param);
		return this.videoPlayHistoryMapper.deleteByParam(param);
	}

	/**
	 * 根据UserIdAndVideoId获取对象
	 */
	@Override
	public VideoPlayHistory getVideoPlayHistoryByUserIdAndVideoId(String userId, String videoId) {
		return this.videoPlayHistoryMapper.selectByUserIdAndVideoId(userId, videoId);
	}

	/**
	 * 根据UserIdAndVideoId修改
	 */
	@Override
	public Integer updateVideoPlayHistoryByUserIdAndVideoId(VideoPlayHistory bean, String userId, String videoId) {
		return this.videoPlayHistoryMapper.updateByUserIdAndVideoId(bean, userId, videoId);
	}

	/**
	 * 根据UserIdAndVideoId删除
	 */
	@Override
	public Integer deleteVideoPlayHistoryByUserIdAndVideoId(String userId, String videoId) {
		return this.videoPlayHistoryMapper.deleteByUserIdAndVideoId(userId, videoId);
	}

	/**
	 * 保存播放历史：主键为(用户ID, 视频ID)，存在则更新，不存在则新增
	 */
	@Override
	public void saveHistory(String userId, String videoId, Integer partIndex) {
		VideoPlayHistory videoPlayHistory = new VideoPlayHistory();
		videoPlayHistory.setUserId(userId);
		videoPlayHistory.setVideoId(videoId);
		// 历史记录里保存分P ID：按 视频ID + 分P索引 查出来，切P后下次打开能定位到上次看的分P
		videoPlayHistory.setPartId(getPartId(videoId, partIndex));
		// 上次播放时间为当前时间
		videoPlayHistory.setLastUpdateTime(new Date());
		this.videoPlayHistoryMapper.insertOrUpdate(videoPlayHistory);
	}

	/**
	 * 按 视频ID + 分P索引 查询分P ID（先查正式表，正式表没有该分P时查上传表）
	 */
	private String getPartId(String videoId, Integer partIndex) {
		if (partIndex == null) {
			return null;
		}
		VideoPartInfoQuery partInfoQuery = new VideoPartInfoQuery();
		partInfoQuery.setVideoId(videoId);
		partInfoQuery.setPartIndex(partIndex);
		List<VideoPartInfo> partInfoList = this.videoPartInfoService.findListByParam(partInfoQuery);
		if (partInfoList != null && !partInfoList.isEmpty()) {
			return partInfoList.get(0).getPartId();
		}
		VideoPartInfoPostQuery partInfoPostQuery = new VideoPartInfoPostQuery();
		partInfoPostQuery.setVideoId(videoId);
		partInfoPostQuery.setPartIndex(partIndex);
		List<VideoPartInfoPost> partInfoPostList = this.videoPartInfoPostService.findListByParam(partInfoPostQuery);
		if (partInfoPostList == null || partInfoPostList.isEmpty()) {
			return null;
		}
		return partInfoPostList.get(0).getPartId();
	}
}