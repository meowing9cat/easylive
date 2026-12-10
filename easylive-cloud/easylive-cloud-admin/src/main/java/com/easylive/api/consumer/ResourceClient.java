package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * admin 调用 resource 的文件服务（文件由 resource 提供，admin 只做转发）
 * 返回 feign.Response，方便把文件流直接写入当前响应
 */
@FeignClient(name = Constants.SERVER_NAME_RESOURCE)
public interface ResourceClient {

    /**
     * 获取资源文件（图片等静态资源）
     */
    @GetMapping(Constants.PATH_INNER + "/file/getResource")
    Response getResource(@RequestParam String sourceName);

    /**
     * 获取视频分P的m3u8文件
     */
    @GetMapping(Constants.PATH_INNER + "/file/videoResource/{partId}")
    Response getVideoResource(@PathVariable String partId);

    /**
     * 获取视频分P的 ts 分片文件
     */
    @GetMapping(Constants.PATH_INNER + "/file/videoResource/{partId}/{ts:.+}")
    Response getVideoResourceTs(@PathVariable String partId, @PathVariable String ts);
}
