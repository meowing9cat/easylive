package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoInfo;
import com.easylive.entity.po.VideoInfoPost;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * interact 调用 web 的内部接口（视频数据归属 web，interact 不能直接查视频表）
 */
@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface VideoClient {

    /**
     * 根据视频ID获取视频稿件信息（发送消息时取 up 主ID、审核状态）
     *
     * @param videoId 视频ID
     * @return 稿件信息，视频不存在时返回 null
     */
    @PostMapping(Constants.PATH_INNER + "/video/getVideoInfoPostByVideoId")
    VideoInfoPost getVideoInfoPostByVideoId(@RequestParam("videoId") String videoId);

    /**
     * 根据分P ID查询所属视频信息（发弹幕、加载弹幕时校验视频是否存在、是否允许发弹幕）
     *
     * @param partId 分P ID
     * @return 视频信息，分P或视频不存在时返回 null
     */
    @PostMapping(Constants.PATH_INNER + "/video/getVideoInfoByPartId")
    VideoInfo getVideoInfoByPartId(@RequestParam("partId") String partId);

    /**
     * 根据视频ID查询视频信息（正式表；发评论、删除弹幕时校验视频是否存在、取 up 主ID）
     *
     * @param videoId 视频ID
     * @return 视频信息，正式表没有该视频时返回 null
     */
    @PostMapping(Constants.PATH_INNER + "/video/getVideoInfoByVideoId")
    VideoInfo getVideoInfoByVideoId(@RequestParam("videoId") String videoId);

    /**
     * 视频弹幕数变化（数据库内 x=x+n，弹幕入库/删除后调用）
     *
     * @param videoId 视频ID
     * @param count   变化数量（增加传正数，删除传负数）
     */
    @PostMapping(Constants.PATH_INNER + "/video/updateBulletCommentCount")
    void updateBulletCommentCount(@RequestParam("videoId") String videoId, @RequestParam("count") Integer count);

    /**
     * 视频评论数变化（数据库内 x=x+n，一级评论入库/删除后调用）
     *
     * @param videoId 视频ID
     * @param count   变化数量（增加传正数，删除传负数）
     */
    @PostMapping(Constants.PATH_INNER + "/video/updateCommentCount")
    void updateCommentCount(@RequestParam("videoId") String videoId, @RequestParam("count") Integer count);

    /**
     * 视频点赞数变化（数据库内 x=x+n，点赞/取消点赞后调用）
     *
     * @param videoId 视频ID
     * @param count   变化数量（点赞传正数，取消点赞传负数）
     */
    @PostMapping(Constants.PATH_INNER + "/video/updateLikeCount")
    void updateLikeCount(@RequestParam("videoId") String videoId, @RequestParam("count") Integer count);

    /**
     * 视频收藏数变化（数据库内 x=x+n，收藏/取消收藏后调用）
     *
     * @param videoId 视频ID
     * @param count   变化数量（收藏传正数，取消收藏传负数）
     */
    @PostMapping(Constants.PATH_INNER + "/video/updateCollectCount")
    void updateCollectCount(@RequestParam("videoId") String videoId, @RequestParam("count") Integer count);

    /**
     * 视频投币数变化（数据库内 x=x+n，投币后调用）
     *
     * @param videoId 视频ID
     * @param count   变化数量（投币数量）
     */
    @PostMapping(Constants.PATH_INNER + "/video/updateCoinCount")
    void updateCoinCount(@RequestParam("videoId") String videoId, @RequestParam("count") Integer count);
}
