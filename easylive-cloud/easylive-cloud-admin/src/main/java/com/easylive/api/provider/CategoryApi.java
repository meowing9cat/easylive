package com.easylive.api.provider;


import com.easylive.component.RedisComponent;
import com.easylive.controller.CategoryController;
import com.easylive.entity.constants.Constants;
import com.easylive.entity.po.CategoryInfo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping(Constants.PATH_INNER + "/category")
@Validated
public class CategoryApi {

    @Resource
    private CategoryController categoryController;

    @Resource
    private RedisComponent redisComponent;

    @PostMapping("/getCategoryList")
    @Transactional(rollbackFor = Exception.class)
    public List<CategoryInfo> getCategoryList() {
        categoryController.updateCategoryCache();
        return redisComponent.getCategoryList();
    }

}

