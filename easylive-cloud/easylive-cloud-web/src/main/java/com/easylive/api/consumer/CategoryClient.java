package com.easylive.api.consumer;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.CategoryInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

/**
 * web 调用 admin 的分类服务（admin 内部接口会先重建分类缓存再返回）
 */
@FeignClient(name = Constants.SERVER_NAME_ADMIN)
public interface CategoryClient {

    @PostMapping(Constants.PATH_INNER + "/category/getCategoryList")
    List<CategoryInfo> getCategoryList();
}
