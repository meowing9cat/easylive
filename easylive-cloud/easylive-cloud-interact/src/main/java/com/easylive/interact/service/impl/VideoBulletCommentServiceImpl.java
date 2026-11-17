package com.easylive.interact.service.impl;

import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.base.utils.StringTools;
import com.easylive.common.entity.enums.PageSize;
import com.easylive.common.entity.po.VideoBulletComment;
import com.easylive.common.entity.query.SimplePage;
import com.easylive.common.entity.query.VideoBulletCommentQuery;
import com.easylive.interact.mappers.VideoBulletCommentMapper;
import com.easylive.interact.service.VideoBulletCommentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 视频弹幕表 业务接口实现
 */
@Service("videoBulletCommentService")
public class VideoBulletCommentServiceImpl implements VideoBulletCommentService {

	@Resource
	private VideoBulletCommentMapper<VideoBulletComment, VideoBulletCommentQuery> videoBulletCommentMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoBulletComment> findListByParam(VideoBulletCommentQuery param) {
		return this.videoBulletCommentMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoBulletCommentQuery param) {
		return this.videoBulletCommentMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoBulletComment> findListByPage(VideoBulletCommentQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoBulletComment> list = this.findListByParam(param);
		PaginationResultVO<VideoBulletComment> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoBulletComment bean) {
		return this.videoBulletCommentMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoBulletComment> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoBulletCommentMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoBulletComment> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoBulletCommentMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoBulletComment bean, VideoBulletCommentQuery param) {
		StringTools.checkParam(param);
		return this.videoBulletCommentMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoBulletCommentQuery param) {
		StringTools.checkParam(param);
		return this.videoBulletCommentMapper.deleteByParam(param);
	}

	/**
	 * 根据BulletCommentId获取对象
	 */
	@Override
	public VideoBulletComment getVideoBulletCommentByBulletCommentId(Integer bulletCommentId) {
		return this.videoBulletCommentMapper.selectByBulletCommentId(bulletCommentId);
	}

	/**
	 * 根据BulletCommentId修改
	 */
	@Override
	public Integer updateVideoBulletCommentByBulletCommentId(VideoBulletComment bean, Integer bulletCommentId) {
		return this.videoBulletCommentMapper.updateByBulletCommentId(bean, bulletCommentId);
	}

	/**
	 * 根据BulletCommentId删除
	 */
	@Override
	public Integer deleteVideoBulletCommentByBulletCommentId(Integer bulletCommentId) {
		return this.videoBulletCommentMapper.deleteByBulletCommentId(bulletCommentId);
	}
}