package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.VideoPartInfo;
import com.easylive.entity.po.VideoPartInfoPost;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface VideoClient {

    @PostMapping(Constants.PATH_INNER + "/video/transferVideoPart4Db")
    void transferVideoPart4Db(@RequestParam String videoId, @RequestParam String uploadId, @RequestParam String userId,
                                     @RequestBody VideoPartInfoPost updatePartPost);

    /**
     * 根据分P ID获取分P信息（正式表没有时返回上传表中的信息），不存在时返回 null
     */
    @PostMapping(Constants.PATH_INNER + "/video/getVideoPartInfoByPartId")
    VideoPartInfo getVideoPartInfoByPartId(@RequestParam String partId);
}
