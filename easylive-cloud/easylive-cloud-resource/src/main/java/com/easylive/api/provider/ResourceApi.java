package com.easylive.api.provider;


import com.easylive.controller.FileController;
import com.easylive.entity.constants.Constants;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 * resource 内部文件接口（admin 等其它服务通过 Feign 调用）
 * 复用 FileController 的实现，文件直接写入当前响应流
 */
@RestController
@RequestMapping(Constants.PATH_INNER + "/file")
@Validated
public class ResourceApi {

    @Resource
    private FileController fileController;

    /**
     * 获取资源文件（图片等静态资源）
     */
    @GetMapping("/getResource")
    public void getResource(HttpServletResponse response, @RequestParam String sourceName) {
        fileController.getResource(response, sourceName);
    }

    /**
     * 获取视频分P的m3u8文件
     */
    @GetMapping("/videoResource/{partId}")
    public void getVideoResource(HttpServletRequest request, HttpServletResponse response, @PathVariable String partId) {
        fileController.getVideoResource(request, response, partId);
    }

    /**
     * 获取视频分P的 ts 分片文件
     */
    @GetMapping("/videoResource/{partId}/{ts:.+}")
    public void getVideoResourceTs(HttpServletResponse response, @PathVariable String partId, @PathVariable String ts) {
        fileController.getVideoResourceTs(response, partId, ts);
    }
}

