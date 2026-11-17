package com.easylive.web.service.impl;

import com.easylive.base.entity.vo.PaginationResultVO;
import com.easylive.base.utils.StringTools;
import com.easylive.common.entity.enums.PageSize;
import com.easylive.common.entity.po.UserFocus;
import com.easylive.common.entity.query.SimplePage;
import com.easylive.common.entity.query.UserFocusQuery;
import com.easylive.web.mappers.UserFocusMapper;
import com.easylive.web.service.UserFocusService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 用户关注表 业务接口实现
 */
@Service("userFocusService")
public class UserFocusServiceImpl implements UserFocusService {

	@Resource
	private UserFocusMapper<UserFocus, UserFocusQuery> userFocusMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserFocus> findListByParam(UserFocusQuery param) {
		return this.userFocusMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserFocusQuery param) {
		return this.userFocusMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserFocus> findListByPage(UserFocusQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserFocus> list = this.findListByParam(param);
		PaginationResultVO<UserFocus> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserFocus bean) {
		return this.userFocusMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserFocus> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userFocusMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserFocus> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userFocusMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserFocus bean, UserFocusQuery param) {
		StringTools.checkParam(param);
		return this.userFocusMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserFocusQuery param) {
		StringTools.checkParam(param);
		return this.userFocusMapper.deleteByParam(param);
	}

	/**
	 * 根据Id获取对象
	 */
	@Override
	public UserFocus getUserFocusById(Integer id) {
		return this.userFocusMapper.selectById(id);
	}

	/**
	 * 根据Id修改
	 */
	@Override
	public Integer updateUserFocusById(UserFocus bean, Integer id) {
		return this.userFocusMapper.updateById(bean, id);
	}

	/**
	 * 根据Id删除
	 */
	@Override
	public Integer deleteUserFocusById(Integer id) {
		return this.userFocusMapper.deleteById(id);
	}

	/**
	 * 根据FollowerUserIdAndBeFollowedUserId获取对象
	 */
	@Override
	public UserFocus getUserFocusByFollowerUserIdAndBeFollowedUserId(String followerUserId, String beFollowedUserId) {
		return this.userFocusMapper.selectByFollowerUserIdAndBeFollowedUserId(followerUserId, beFollowedUserId);
	}

	/**
	 * 根据FollowerUserIdAndBeFollowedUserId修改
	 */
	@Override
	public Integer updateUserFocusByFollowerUserIdAndBeFollowedUserId(UserFocus bean, String followerUserId, String beFollowedUserId) {
		return this.userFocusMapper.updateByFollowerUserIdAndBeFollowedUserId(bean, followerUserId, beFollowedUserId);
	}

	/**
	 * 根据FollowerUserIdAndBeFollowedUserId删除
	 */
	@Override
	public Integer deleteUserFocusByFollowerUserIdAndBeFollowedUserId(String followerUserId, String beFollowedUserId) {
		return this.userFocusMapper.deleteByFollowerUserIdAndBeFollowedUserId(followerUserId, beFollowedUserId);
	}
}