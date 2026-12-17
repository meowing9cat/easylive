package com.easylive.service.impl;

import com.easylive.component.RedisComponent;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.enums.UserStatusEnum;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.exception.BusinessException;
import com.easylive.utils.StringTools;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.po.UserInfo;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.UserFocusQuery;
import com.easylive.entity.query.UserInfoQuery;
import com.easylive.mappers.UserInfoMapper;
import com.easylive.service.UserFocusService;
import com.easylive.service.UserInfoService;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 用户信息 业务接口实现
 */
@Service("userInfoService")
public class UserInfoServiceImpl implements UserInfoService {

	@Resource
	private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

	@Resource
	private UserFocusService userFocusService;

	@Resource
	private RedisComponent redisComponent;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserInfo> findListByParam(UserInfoQuery param) {
		return this.userInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserInfoQuery param) {
		return this.userInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserInfo> findListByPage(UserInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserInfo> list = this.findListByParam(param);
		PaginationResultVO<UserInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserInfo bean) {
		return this.userInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserInfo bean, UserInfoQuery param) {
		StringTools.checkParam(param);
		return this.userInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserInfoQuery param) {
		StringTools.checkParam(param);
		return this.userInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据UserId获取对象
	 */
	@Override
	public UserInfo getUserInfoByUserId(String userId) {
		return this.userInfoMapper.selectByUserId(userId);
	}

	/**
	 * 根据UserId修改
	 */
	@Override
	public Integer updateUserInfoByUserId(UserInfo bean, String userId) {
		return this.userInfoMapper.updateByUserId(bean, userId);
	}

	/**
	 * 根据UserId删除
	 */
	@Override
	public Integer deleteUserInfoByUserId(String userId) {
		return this.userInfoMapper.deleteByUserId(userId);
	}

	/**
	 * 根据Email获取对象
	 */
	@Override
	public UserInfo getUserInfoByEmail(String email) {
		return this.userInfoMapper.selectByEmail(email);
	}

	/**
	 * 根据Email修改
	 */
	@Override
	public Integer updateUserInfoByEmail(UserInfo bean, String email) {
		return this.userInfoMapper.updateByEmail(bean, email);
	}

	/**
	 * 根据Email删除
	 */
	@Override
	public Integer deleteUserInfoByEmail(String email) {
		return this.userInfoMapper.deleteByEmail(email);
	}

	/**
	 * 根据NickName获取对象
	 */
	@Override
	public UserInfo getUserInfoByNickName(String nickName) {
		return this.userInfoMapper.selectByNickName(nickName);
	}

	/**
	 * 根据NickName修改
	 */
	@Override
	public Integer updateUserInfoByNickName(UserInfo bean, String nickName) {
		return this.userInfoMapper.updateByNickName(bean, nickName);
	}

    /**
	 * 根据NickName删除
	 */
	@Override
	public Integer deleteUserInfoByNickName(String nickName) {
		return this.userInfoMapper.deleteByNickName(nickName);
	}

	/**
	 * 用户注册
	 *
	 * @param email    邮箱
	 * @param password 密码（明文）
	 * @param nickName 昵称
	 */
	@Override
	public void register(String email, String password, String nickName) {
		if (StringTools.isEmpty(email) || !email.matches(Constants.REGEX_EMAIL)) {
			throw new BusinessException("邮箱格式不正确");
		}
		if (StringTools.isEmpty(password) || !password.matches(Constants.REGEX_PASSWORD)) {
			throw new BusinessException("密码为6-16位，且须同时包含字母和数字");
		}
		if (StringUtils.isEmpty(nickName)) {
			throw new BusinessException("昵称不能为空");
		}

		UserInfo emailUserInfo = this.userInfoMapper.selectByEmail(email);
		if (emailUserInfo != null) {
			throw new BusinessException("邮箱已存在");
		}
		UserInfo nickNameUserInfo = this.userInfoMapper.selectByNickName(nickName);
		if (nickNameUserInfo != null) {
			throw new BusinessException("昵称已存在");
		}

		UserInfo userInfo = new UserInfo();
		userInfo.setUserId(StringTools.getRandomString(Constants.USER_ID_LENGTH));
		userInfo.setEmail(email);
		userInfo.setNickName(nickName);
		userInfo.setPassword(DigestUtils.md5Hex(password));
		//TODO 读取系统设置初始化硬币数
		userInfo.setCurrentCoinCount(10);
		userInfo.setTotalCoinCount(10);
				userInfo.setStatus(UserStatusEnum.NORMAL.getStatus());
		userInfo.setJoinTime(new Date());
		this.userInfoMapper.insert(userInfo);
	}

    /**
	 * 用户登录
	 *
	 * @param email    邮箱
	 * @param password 密码（明文）
	 * @param ip       登录IP
	 * @return 登录用户信息（含 token）
	 */
	@Override
	public UserInfoRedisDto login(String email, String password, String ip) {
		// 查询数据库中记录，无论任何错误都提示“账号或密码错误”
		UserInfo userInfo = null;
		try {
			userInfo = this.userInfoMapper.selectByEmail(email);
		} catch (Exception e) {
			throw new BusinessException("账号或密码错误");
		}
		if (userInfo == null) {
			throw new BusinessException("账号或密码错误");
		}
		if (!userInfo.getPassword().equals(DigestUtils.md5Hex(password))) {
			throw new BusinessException("账号或密码错误");
		}
		if (!UserStatusEnum.NORMAL.getStatus().equals(userInfo.getStatus())) {
			throw new BusinessException("账号已禁用");
		}

		// 用数据库表信息填写 userInfoRedisDto
		String userId = userInfo.getUserId();
		UserInfoRedisDto userInfoRedisDto = new UserInfoRedisDto();
		userInfoRedisDto.setUserId(userId);
		userInfoRedisDto.setNickName(userInfo.getNickName());
		userInfoRedisDto.setAvatar(userInfo.getAvatar());
		userInfoRedisDto.setCurrentCoinCount(userInfo.getCurrentCoinCount());

		// 粉丝数：被关注者为当前用户
		UserFocusQuery fansQuery = new UserFocusQuery();
		fansQuery.setBeFollowedUserId(userId);
		Integer fansCount = this.userFocusService.findCountByParam(fansQuery);
		userInfoRedisDto.setFansCount(fansCount == null ? 0 : fansCount);

		// 关注数：关注者为当前用户
		UserFocusQuery focusQuery = new UserFocusQuery();
		focusQuery.setFollowerUserId(userId);
		Integer focusCount = this.userFocusService.findCountByParam(focusQuery);
		userInfoRedisDto.setFocusCount(focusCount == null ? 0 : focusCount);

		// 保存到 redis
		redisComponent.saveTokenUserInfo(userInfoRedisDto);

		// 更新上次登录时间、上次登录IP
		UserInfo updateUserInfo = new UserInfo();
		updateUserInfo.setLastLoginIp(ip);
		updateUserInfo.setLastLoginTime(new Date());
		this.userInfoMapper.updateByUserId(updateUserInfo, userId);

		return userInfoRedisDto;
	}

	/**
	 * 增加用户硬币（当前硬币、累计硬币同时增加）
	 *
	 * @param userId    用户ID
	 * @param coinCount 增加的硬币数
	 */
	@Override
	public void addCoinCount(String userId, Integer coinCount) {
		if (StringTools.isEmpty(userId) || coinCount == null || coinCount <= 0) {
			return;
		}
		this.userInfoMapper.updateCoinCount(userId, coinCount);
	}

	/**
	 * 原子增减用户硬币：正数增加（当前硬币、累计硬币同时增加），负数减少（只减当前硬币）；
	 * 更新后当前硬币不能为负数（硬币不够时不更新，返回0）
	 *
	 * @param userId    用户ID
	 * @param coinCount 硬币变化数量（增加传正数，减少传负数）
	 * @return 更新条数
	 */
	@Override
	public Integer updateCoinCount(String userId, Integer coinCount) {
		if (StringTools.isEmpty(userId) || coinCount == null || coinCount == 0) {
			return 0;
		}
		return this.userInfoMapper.updateCoinCount(userId, coinCount);
	}
}