package com.easylive.service;

import com.easylive.entity.po.VideoInfoPost;
import com.easylive.entity.po.VideoPartInfoPost;

import java.util.List;

/**
 * 用户中心投稿 业务接口
 */
public interface UCenterPostVideoService {

	/**
	 * 投稿视频（新增或修改）：校验封面文件、分区、分P数量后，写入视频与分P信息，新增分P放入转码队列，删除的分P放入待删除队列
	 *
	 * @param videoId   视频ID（空表示新增，非空表示修改）
	 * @param userId    投稿用户ID
	 * @param videoInfo 视频信息（封面、名称、分区、标签、简介、评论/弹幕开关），videoId/userId/status 由本方法赋值
	 * @param partList  分P列表（新增分P带 uploadId，已有分P带 partId）
	 * @return 视频ID
	 */
	String postVideo(String videoId, String userId, VideoInfoPost videoInfo, List<VideoPartInfoPost> partList);
}
