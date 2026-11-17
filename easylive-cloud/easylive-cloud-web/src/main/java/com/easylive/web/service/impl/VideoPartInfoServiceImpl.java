package com.easylive.web.service.impl;

import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.base.utils.StringTools;
import com.easylive.common.entity.enums.PageSize;
import com.easylive.common.entity.po.VideoPartInfo;
import com.easylive.common.entity.query.SimplePage;
import com.easylive.common.entity.query.VideoPartInfoQuery;
import com.easylive.web.mappers.VideoPartInfoMapper;
import com.easylive.web.service.VideoPartInfoService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 视频分P信息表 业务接口实现
 */
@Service("videoPartInfoService")
public class VideoPartInfoServiceImpl implements VideoPartInfoService {

	@Resource
	private VideoPartInfoMapper<VideoPartInfo, VideoPartInfoQuery> videoPartInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoPartInfo> findListByParam(VideoPartInfoQuery param) {
		return this.videoPartInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoPartInfoQuery param) {
		return this.videoPartInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoPartInfo> findListByPage(VideoPartInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoPartInfo> list = this.findListByParam(param);
		PaginationResultVO<VideoPartInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoPartInfo bean) {
		return this.videoPartInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoPartInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoPartInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoPartInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoPartInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoPartInfo bean, VideoPartInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoPartInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoPartInfoQuery param) {
		StringTools.checkParam(param);
		return this.videoPartInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据PartId获取对象
	 */
	@Override
	public VideoPartInfo getVideoPartInfoByPartId(String partId) {
		return this.videoPartInfoMapper.selectByPartId(partId);
	}

	/**
	 * 根据PartId修改
	 */
	@Override
	public Integer updateVideoPartInfoByPartId(VideoPartInfo bean, String partId) {
		return this.videoPartInfoMapper.updateByPartId(bean, partId);
	}

	/**
	 * 根据PartId删除
	 */
	@Override
	public Integer deleteVideoPartInfoByPartId(String partId) {
		return this.videoPartInfoMapper.deleteByPartId(partId);
	}
}