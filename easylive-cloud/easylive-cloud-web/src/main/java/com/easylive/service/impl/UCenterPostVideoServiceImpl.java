package com.easylive.service.impl;

import com.easylive.api.consumer.CategoryClient;
import com.easylive.component.RedisComponent;
import com.easylive.entity.config.AppConfig;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.SysSettingDto;
import com.easylive.entity.enums.AllowBulletCommentEnum;
import com.easylive.entity.enums.AllowCommentEnum;
import com.easylive.entity.enums.TransferResultEnum;
import com.easylive.entity.enums.UpdateTypeEnum;
import com.easylive.entity.enums.VideoStatusEnum;
import com.easylive.entity.po.CategoryInfo;
import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.po.VideoPartInfoPost;
import com.easylive.entity.query.VideoInfoPostQuery;
import com.easylive.entity.query.VideoPartInfoPostQuery;
import com.easylive.entity.query.VideoPartInfoQuery;
import com.easylive.exception.BusinessException;
import com.easylive.service.UCenterPostVideoService;
import com.easylive.service.VideoInfoPostService;
import com.easylive.service.VideoPartInfoPostService;
import com.easylive.service.VideoPartInfoService;
import com.easylive.utils.StringTools;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户中心投稿 业务接口实现
 */
@Service("uCenterPostVideoService")
public class UCenterPostVideoServiceImpl implements UCenterPostVideoService {

	@Resource
	private RedisComponent redisComponent;

	@Resource
	private AppConfig appConfig;

	@Resource
	private VideoInfoPostService videoInfoPostService;

	@Resource
	private VideoPartInfoService videoPartInfoService;

	@Resource
	private VideoPartInfoPostService videoPartInfoPostService;

    @Resource
    private CategoryClient categoryClient;

	@Override
    @Transactional(rollbackFor = Exception.class)
	public String postVideo(String videoId, String userId, VideoInfoPost videoInfo, List<VideoPartInfoPost> partList) {
		// 1. 封面文件（读资源文件夹）、分区（读redis分类缓存）、分P数量、是否允许评论/弹幕 校验
		checkVideoCover(videoInfo.getVideoCover());
		checkCategory(videoInfo.getpCategoryId(), videoInfo.getCategoryId());
		checkPartList(partList);
		checkAllow(videoInfo);

		boolean isAdd = StringTools.isEmpty(videoId);
		Date now = new Date();

		// 2. 修改时：视频必须存在且状态允许修改（转码中0、待审核2 期间不允许修改）
		if (!isAdd) {
			VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
			videoInfoPostQuery.setVideoId(videoId);
			videoInfoPostQuery.setUserId(userId);
			List<VideoInfoPost> videoInfoPostList = videoInfoPostService.findListByParam(videoInfoPostQuery);
			if (videoInfoPostList.isEmpty()) {
				throw new BusinessException("视频不存在");
			}
			VideoStatusEnum statusEnum = VideoStatusEnum.getByStatus(videoInfoPostList.get(0).getStatus());
			// 0转码中、2待审核 期间不允许修改
			if (VideoStatusEnum.TRANSFERRING == statusEnum || VideoStatusEnum.PENDING_AUDIT == statusEnum) {
				throw new BusinessException("视频正在转码或待审核，不允许修改");
			}
		} else {
			videoId = StringTools.getRandomString(Constants.VIDEO_ID_LENGTH);
		}

		// 3. 对比正式分P表：找出被删除的分P
		List<String> delPartIdList = new ArrayList<>();
		List<String> delPartPathList = new ArrayList<>();
		Map<String, VideoPartInfo> dbPartMap = new HashMap<>();
		if (!isAdd) {
			VideoPartInfoQuery videoPartInfoQuery = new VideoPartInfoQuery();
			videoPartInfoQuery.setVideoId(videoId);
			List<VideoPartInfo> dbPartList = videoPartInfoService.findListByParam(videoPartInfoQuery);
			dbPartMap = dbPartList.stream().collect(Collectors.toMap(VideoPartInfo::getPartId, dbPart -> dbPart));
			// 本次没有提交的分P就是被删除的分P
			Set<String> submitPartIdSet = partList.stream()
					.map(VideoPartInfoPost::getPartId)
					.filter(partId -> !StringTools.isEmpty(partId))
					.collect(Collectors.toSet());
			for (VideoPartInfo dbPart : dbPartList) {
				if (!submitPartIdSet.contains(dbPart.getPartId())) {
					delPartIdList.add(dbPart.getPartId());
					// file_path 存的就是分P目录（后续删除文件用）
					if (!StringTools.isEmpty(dbPart.getFilePath())) {
						delPartPathList.add(dbPart.getFilePath());
					}
				}
			}
		}

		// 4. 组装分P：新增的生成 partId 与默认状态，已有的只更新名称、排序与更新状态
		List<VideoPartInfoPost> addPartList = new ArrayList<>();
		List<VideoPartInfoPost> updatePartList = new ArrayList<>();
		for (int i = 0; i < partList.size(); i++) {
			VideoPartInfoPost partInfoPost = partList.get(i);
			// 排序由分P在列表中的顺序决定，从1开始
			partInfoPost.setPartIndex(i + 1);
			partInfoPost.setVideoId(videoId);
			partInfoPost.setUserId(userId);
			if (StringTools.isEmpty(partInfoPost.getPartId())) {
				// 新增分P：必须有名称和上传ID（上传ID用来取分片），转码中、有更新
				if (StringTools.isEmpty(partInfoPost.getPartName())) {
					throw new BusinessException("分P名称不能为空");
				}
				if (StringTools.isEmpty(partInfoPost.getUploadId())) {
					throw new BusinessException("分P文件未上传，请重新上传");
				}
				partInfoPost.setPartId(StringTools.getRandomString(Constants.PART_ID_LENGTH));
				partInfoPost.setTransferResult(TransferResultEnum.TRANSFERRING.getTransferResult());
				partInfoPost.setUpdateType(UpdateTypeEnum.UPDATE.getUpdateType());
				addPartList.add(partInfoPost);
				continue;
			}
			// 已有分P：正式表里找不到的也照样更新（按 partId+videoId 更新，找不到就影响 0 行）
			VideoPartInfo dbPart = dbPartMap.get(partInfoPost.getPartId());
			// 只改了排序（名称没变）为无更新，否则为有更新
			VideoPartInfoPost updatePart = new VideoPartInfoPost();
			updatePart.setPartId(partInfoPost.getPartId());
			updatePart.setPartName(partInfoPost.getPartName());
			updatePart.setPartIndex(partInfoPost.getPartIndex());
			updatePart.setUpdateType(dbPart != null && Objects.equals(dbPart.getPartName(), partInfoPost.getPartName())
					? UpdateTypeEnum.NONE.getUpdateType() : UpdateTypeEnum.UPDATE.getUpdateType());
			updatePartList.add(updatePart);
		}
		// 5. 视频信息入库（新增）或更新（修改）
		videoInfo.setLastUpdateTime(now);
		if (isAdd) {
			videoInfo.setVideoId(videoId);
			videoInfo.setUserId(userId);
			videoInfo.setStatus(VideoStatusEnum.TRANSFERRING.getStatus());
			videoInfo.setCreateTime(now);
			videoInfoPostService.add(videoInfo);
		} else {
			// 有新增分P要重新转码，视频回到转码中；只是改名/删减分P则直接进待审核
			videoInfo.setStatus(addPartList.isEmpty()
					? VideoStatusEnum.PENDING_AUDIT.getStatus() : VideoStatusEnum.TRANSFERRING.getStatus());
			videoInfoPostService.updateVideoInfoPostByVideoId(videoInfo, videoId);
		}

		// 6. 删除被删除的分P：删上传表记录（目前操作的都是上传表），文件进入视频的待删除队列
		for (String delPartId : delPartIdList) {
			videoPartInfoPostService.deleteVideoPartInfoPostByPartId(delPartId);
		}
		if (!delPartPathList.isEmpty()) {
			redisComponent.addVideoPart2DelQueue(videoId, delPartPathList);
		}

		// 7. 更新已有分P（名称、排序、更新状态），条件带 videoId 防止改到其它视频的分P
		for (VideoPartInfoPost updatePart : updatePartList) {
			VideoPartInfoPostQuery updateQuery = new VideoPartInfoPostQuery();
			updateQuery.setPartId(updatePart.getPartId());
			updateQuery.setVideoId(videoId);
			VideoPartInfoPost updateBean = new VideoPartInfoPost();
			updateBean.setPartName(updatePart.getPartName());
			updateBean.setPartIndex(updatePart.getPartIndex());
			updateBean.setUpdateType(updatePart.getUpdateType());
			videoPartInfoPostService.updateByParam(updateBean, updateQuery);
		}

		// 8. 新增分P入库，再放入转码队列（先入库，避免转码线程取到任务时库里还没有记录）
		for (VideoPartInfoPost addPart : addPartList) {
			videoPartInfoPostService.add(addPart);
		}
		if (!addPartList.isEmpty()) {
			redisComponent.addVideoPart2TransferQueue(addPartList);
		}

		return videoId;
	}
	
	/**
	 * 校验封面文件是否存在：videoCover 为 uploadImage 返回的相对 file 目录的路径（如 cover/20260101/xxx.jpg），
	 * 拼上「项目文件夹 + file/」后到磁盘上确认文件存在
	 */
	private void checkVideoCover(String videoCover) {
		if (StringTools.isEmpty(videoCover) || videoCover.contains("..")) {
			throw new BusinessException("封面路径不正确");
		}
		// 统一分隔符、去掉开头的 /，兼容 cover/xxx 与 /file/cover/xxx 两种传法
		String filePath = videoCover.trim().replace("\\", "/");
		while (filePath.startsWith("/")) {
			filePath = filePath.substring(1);
		}
		if (!filePath.startsWith(Constants.FILE_FOLDER)) {
			filePath = Constants.FILE_FOLDER + filePath;
		}
		File coverFile = new File(appConfig.getProjectFolder() + filePath);
		if (!coverFile.exists() || !coverFile.isFile()) {
			throw new BusinessException("封面文件不存在，请重新上传");
		}
	}

	/**
	 * 校验分区是否存在：读 redis 分类缓存（二级树），一级分区必须是顶级节点，二级分区必须属于该一级分区
	 */
	private void checkCategory(Integer pCategoryId, Integer categoryId) {
		if (pCategoryId == null) {
			throw new BusinessException("请选择一级分区");
		}
		List<CategoryInfo> categoryList = redisComponent.getCategoryList();
		if (categoryList == null || categoryList.isEmpty()) {
			categoryList = categoryClient.getCategoryList();
		}
		CategoryInfo parentCategory = null;
		for (CategoryInfo categoryInfo : categoryList) {
			if (Constants.CATEGORY_TOP_PARENT_ID.equals(categoryInfo.getpCategoryId())
					&& pCategoryId.equals(categoryInfo.getCategoryId())) {
				parentCategory = categoryInfo;
				break;
			}
		}
		if (parentCategory == null) {
			throw new BusinessException("一级分区不存在");
		}
		// 二级分区可以不选，只挂在一级分区下
		if (categoryId == null) {
			return;
		}
		if (parentCategory.getChildren() != null) {
			for (CategoryInfo childCategory : parentCategory.getChildren()) {
				if (categoryId.equals(childCategory.getCategoryId())) {
					return;
				}
			}
		}
		throw new BusinessException("二级分区不存在");
	}

	/**
	 * 校验是否允许发评论、是否允许发弹幕：只允许 0 否、1 是
	 */
	private void checkAllow(VideoInfoPost videoInfo) {
		if (AllowCommentEnum.getByAllowComment(videoInfo.getAllowComment()) == null) {
			throw new BusinessException("是否允许发评论参数不正确");
		}
		if (AllowBulletCommentEnum.getByAllowBulletComment(videoInfo.getAllowBulletComment()) == null) {
			throw new BusinessException("是否允许发弹幕参数不正确");
		}
	}

	/**
	 * 校验分P列表：不能为空，数量不超过系统设置
	 */
	private void checkPartList(List<VideoPartInfoPost> partList) {
		if (partList == null || partList.isEmpty()) {
			throw new BusinessException("分P不能为空");
		}
		SysSettingDto sysSettingDto = redisComponent.getSysSetting();
		if (partList.size() > sysSettingDto.getVideoPcount()) {
			throw new BusinessException("分P数量超过系统限制（" + sysSettingDto.getVideoPcount() + "个）");
		}
	}
}
