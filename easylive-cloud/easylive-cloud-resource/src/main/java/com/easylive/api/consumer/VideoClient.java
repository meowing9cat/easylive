package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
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
}
