package com.easylive.service.impl;

import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.utils.StringTools;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.VideoPartInfoPostQuery;
import com.easylive.mappers.VideoPartInfoPostMapper;
import com.easylive.service.VideoPartInfoPostService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 视频分P上传表 业务接口实现
 */
@Service("videoPartInfoPostService")
public class VideoPartInfoPostServiceImpl implements VideoPartInfoPostService {

	@Resource
	private VideoPartInfoPostMapper<VideoPartInfoPost, VideoPartInfoPostQuery> videoPartInfoPostMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoPartInfoPost> findListByParam(VideoPartInfoPostQuery param) {
		return this.videoPartInfoPostMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoPartInfoPostQuery param) {
		return this.videoPartInfoPostMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoPartInfoPost> findListByPage(VideoPartInfoPostQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoPartInfoPost> list = this.findListByParam(param);
		PaginationResultVO<VideoPartInfoPost> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoPartInfoPost bean) {
		return this.videoPartInfoPostMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoPartInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoPartInfoPostMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoPartInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoPartInfoPostMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoPartInfoPost bean, VideoPartInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoPartInfoPostMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoPartInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoPartInfoPostMapper.deleteByParam(param);
	}

	/**
	 * 根据PartId获取对象
	 */
	@Override
	public VideoPartInfoPost getVideoPartInfoPostByPartId(String partId) {
		return this.videoPartInfoPostMapper.selectByPartId(partId);
	}

	/**
	 * 根据PartId修改
	 */
	@Override
	public Integer updateVideoPartInfoPostByPartId(VideoPartInfoPost bean, String partId) {
		return this.videoPartInfoPostMapper.updateByPartId(bean, partId);
	}

	/**
	 * 根据PartId删除
	 */
	@Override
	public Integer deleteVideoPartInfoPostByPartId(String partId) {
		return this.videoPartInfoPostMapper.deleteByPartId(partId);
	}

	/**
	 * 根据UploadIdAndUserId获取对象
	 */
	@Override
	public VideoPartInfoPost getVideoPartInfoPostByUploadIdAndUserId(String uploadId, String userId) {
		return this.videoPartInfoPostMapper.selectByUploadIdAndUserId(uploadId, userId);
	}

	/**
	 * 根据UploadIdAndUserId修改
	 */
	@Override
	public Integer updateVideoPartInfoPostByUploadIdAndUserId(VideoPartInfoPost bean, String uploadId, String userId) {
		return this.videoPartInfoPostMapper.updateByUploadIdAndUserId(bean, uploadId, userId);
	}

	/**
	 * 根据UploadIdAndUserId删除
	 */
	@Override
	public Integer deleteVideoPartInfoPostByUploadIdAndUserId(String uploadId, String userId) {
		return this.videoPartInfoPostMapper.deleteByUploadIdAndUserId(uploadId, userId);
	}

	/**
	 * 根据VideoId统计分P总时长（秒）
	 */
	@Override
	public Integer findSumDurationByVideoId(String videoId) {
		return this.videoPartInfoPostMapper.selectSumDurationByVideoId(videoId);
	}
}