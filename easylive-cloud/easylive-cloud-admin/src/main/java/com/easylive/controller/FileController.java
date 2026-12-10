package com.easylive.controller;

import com.easylive.api.consumer.ResourceClient;
import com.easylive.entity.constants.Constants;
import com.easylive.exception.BusinessException;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collection;
import java.util.Map;

/**
 * 管理端文件接口：文件由 resource 服务提供，这里通过 Feign 拿到文件流后写入当前响应
 * 网关路径为 /admin/file/**，token 从 Cookie 中取（AdminFilter 已支持）
 */
@Slf4j
@RestController
@RequestMapping("/file")
@Validated
public class FileController extends ABaseController {

    /**
     * 需要从 resource 响应中拷贝的响应头（保证文件类型、缓存与 resource 一致）
     */
    private static final String[] COPY_HEADERS = {"Content-Type", "Content-Length", "Cache-Control"};

    @Resource
    private ResourceClient resourceClient;

    /**
     * 获取资源文件（图片等静态资源）
     *
     * @param sourceName 相对项目文件夹的路径
     */
    @GetMapping("/getResource")
    public void getResource(HttpServletResponse response, @NotEmpty String sourceName) {
        copyFile2Response(resourceClient.getResource(sourceName), response);
    }

    /**
     * 获取视频分P的m3u8文件
     *
     * @param partId 分P ID
     */
    @GetMapping("/videoResource/{partId}")
    public void getVideoResource(HttpServletResponse response, @PathVariable String partId) {
        copyFile2Response(resourceClient.getVideoResource(partId), response);
    }

    /**
     * 获取视频分P的 ts 分片文件
     *
     * @param partId 分P ID
     * @param ts     ts 文件名
     */
    @GetMapping("/videoResource/{partId}/{ts:.+}")
    public void getVideoResourceTs(HttpServletResponse response, @PathVariable String partId, @PathVariable String ts) {
        copyFile2Response(resourceClient.getVideoResourceTs(partId, ts), response);
    }

    /**
     * 把 resource 服务返回的响应（文件流）写入当前响应，而不是直接返回给前端
     */
    private void copyFile2Response(Response resourceResponse, HttpServletResponse response) {
        if (resourceResponse == null || resourceResponse.body() == null) {
            return;
        }
        // resource 内部抛异常时返回的是 json，不是文件内容，交给异常处理
        String contentType = getHeader(resourceResponse.headers(), "Content-Type");
        if (contentType != null && contentType.contains("json")) {
            throw new BusinessException("文件不存在");
        }
        for (String headerName : COPY_HEADERS) {
            String headerValue = getHeader(resourceResponse.headers(), headerName);
            if (headerValue != null) {
                response.setHeader(headerName, headerValue);
            }
        }
        try (InputStream inputStream = resourceResponse.body().asInputStream();
             OutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[Constants.FILE_READ_BUFFER_SIZE];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();
        } catch (Exception e) {
            log.error("文件流写入响应失败", e);
        }
    }

    /**
     * 取响应头第一个值（feign 返回的响应头 key 大小写不固定，做忽略大小写匹配）
     */
    private String getHeader(Map<String, Collection<String>> headers, String headerName) {
        for (Map.Entry<String, Collection<String>> entry : headers.entrySet()) {
            if (!headerName.equalsIgnoreCase(entry.getKey())) {
                continue;
            }
            Collection<String> values = entry.getValue();
            if (values != null && !values.isEmpty()) {
                return values.iterator().next();
            }
        }
        return null;
    }
}

