package com.easylive.service.impl;

import com.easylive.api.consumer.VideoClient;
import com.easylive.entity.dto.BulletCommentDto;
import com.easylive.entity.vo.PaginationResultVO;
import com.easylive.utils.StringTools;
import com.easylive.entity.enums.AllowBulletCommentEnum;
import com.easylive.entity.enums.PageSize;
import com.easylive.entity.enums.ResponseCodeEnum;
import com.easylive.entity.po.VideoBulletComment;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.query.SimplePage;
import com.easylive.entity.query.VideoBulletCommentQuery;
import com.easylive.exception.BusinessException;
import com.easylive.mappers.VideoBulletCommentMapper;
import com.easylive.service.VideoBulletCommentService;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * 视频弹幕表 业务接口实现
 */
@Service("videoBulletCommentService")
public class VideoBulletCommentServiceImpl implements VideoBulletCommentService {

	@Resource
	private VideoBulletCommentMapper<VideoBulletComment, VideoBulletCommentQuery> videoBulletCommentMapper;

	@Resource
	private VideoClient videoClient;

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

	/**
	 * 发送弹幕（分布式事务：interact 弹幕入库 + web 视频弹幕数 x=x+1）
	 * 1、视频归属 web，走内部接口按分P查视频，检查视频是否存在、是否允许发弹幕；
	 * 2、填写字段入库：视频ID 由分P反查得到，发送时间取当前时间；
	 * 3、视频弹幕数 +1（web 数据库层面 x=x+1）。
	 */
	@Override
	@GlobalTransactional
	public void postBulletComment(String userId, String partId, Integer time, Integer mode, String color, String text) {
		// 1、视频信息校验：分P不存在或视频还没审核通过时查不到
		VideoInfo videoInfo = videoClient.getVideoInfoByPartId(partId);
		if (videoInfo == null) {
			// 可能是直接调接口引起的参数错误，不给出详细提示
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 不允许发弹幕
		if (AllowBulletCommentEnum.YES != AllowBulletCommentEnum.getByAllowBulletComment(videoInfo.getAllowBulletComment())) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、入库
		VideoBulletComment videoBulletComment = new VideoBulletComment();
		videoBulletComment.setVideoId(videoInfo.getVideoId());
		videoBulletComment.setPartId(partId);
		videoBulletComment.setUserId(userId);
		videoBulletComment.setTime(time);
		videoBulletComment.setMode(mode);
		videoBulletComment.setColor(color);
		videoBulletComment.setText(text);
		videoBulletComment.setPostTime(new Date());
		this.add(videoBulletComment);
		// 3、视频弹幕数 +1（web 正式表，数据库层面 x=x+1）
		videoClient.updateBulletCommentCount(videoInfo.getVideoId(), 1);
	}

	/**
	 * 加载分P的弹幕：视频不存在或不允许发弹幕时返回空集合；按弹幕ID升序（先发先展示）
	 * 播放器只需要时间、位置、颜色、内容
	 */
	@Override
	public List<BulletCommentDto> loadBulletComment(String partId) {
		// 1、视频信息校验：视频不存在、不允许发弹幕都不展示弹幕
		VideoInfo videoInfo = videoClient.getVideoInfoByPartId(partId);
		if (videoInfo == null) {
			return new ArrayList<>();
		}
		if (AllowBulletCommentEnum.YES != AllowBulletCommentEnum.getByAllowBulletComment(videoInfo.getAllowBulletComment())) {
			return new ArrayList<>();
		}
		// 2、查询分P的所有弹幕，按ID升序
		VideoBulletCommentQuery bulletCommentQuery = new VideoBulletCommentQuery();
		bulletCommentQuery.setPartId(partId);
		bulletCommentQuery.setOrderBy("bullet_comment_id asc");
		List<VideoBulletComment> bulletCommentList = this.findListByParam(bulletCommentQuery);
		// 3、只返回播放需要的字段（带弹幕ID，删除弹幕时用）
		List<BulletCommentDto> result = new ArrayList<>();
		for (VideoBulletComment bulletComment : bulletCommentList) {
			BulletCommentDto bulletCommentDto = new BulletCommentDto();
			bulletCommentDto.setBulletCommentId(bulletComment.getBulletCommentId());
			bulletCommentDto.setTime(bulletComment.getTime());
			bulletCommentDto.setMode(bulletComment.getMode());
			bulletCommentDto.setColor(bulletComment.getColor());
			bulletCommentDto.setText(bulletComment.getText());
			result.add(bulletCommentDto);
		}
		return result;
	}

	/**
	 * 删除弹幕（分布式事务：弹幕删除 + web 视频弹幕数 x=x-1）
	 * 1、弹幕必须存在；
	 * 2、当前用户是弹幕发送者，或者是视频 up 主（视频归属 web，走内部接口查视频取 up 主）；
	 * 3、删除弹幕；
	 * 4、视频弹幕数 -1（web 数据库层面 x=x-1）。
	 */
	@Override
	@GlobalTransactional
	public void delBulletComment(String userId, Integer bulletCommentId) {
		// 1、弹幕信息校验
		VideoBulletComment bulletComment = this.getVideoBulletCommentByBulletCommentId(bulletCommentId);
		if (bulletComment == null) {
			// 可能是直接调接口引起的参数错误，不给出详细提示
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		// 2、权限校验：弹幕发送者或视频 up 主
		if (!userId.equals(bulletComment.getUserId())) {
			VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(bulletComment.getVideoId());
			if (videoInfo == null || !userId.equals(videoInfo.getUserId())) {
				throw new BusinessException("无权删除该弹幕");
			}
		}
		// 3、删除弹幕
		this.deleteVideoBulletCommentByBulletCommentId(bulletCommentId);
		// 4、视频弹幕数 -1（web 正式表，数据库层面 x=x-1）
		videoClient.updateBulletCommentCount(bulletComment.getVideoId(), -1);
	}
}