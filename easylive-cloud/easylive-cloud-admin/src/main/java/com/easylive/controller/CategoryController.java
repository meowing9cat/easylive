package com.easylive.controller;

import com.easylive.component.RedisComponent;
import com.easylive.entity.po.CategoryInfo;
import com.easylive.entity.query.CategoryInfoQuery;
import com.easylive.entity.vo.ResponseVO;
import com.easylive.exception.BusinessException;
import com.easylive.service.CategoryInfoService;
import com.easylive.utils.StringTools;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/category")
@Validated
public class CategoryController extends ABaseController {

    @Resource
    private CategoryInfoService categoryInfoService;

    @Resource
    private RedisComponent redisComponent;

    /**
     * 查询分类列表（数据库表信息）
     */
    @PostMapping("/getCategory")
    public ResponseVO getCategory() {
        List<CategoryInfo> categoryInfoList = categoryInfoService.findListByParam(new CategoryInfoQuery());
        return getSuccessResponseVO(categoryInfoList);
    }

    /**
     * 保存或修改分类
     *
     * @param categoryId   分类id，可空，空表示新增，非空表示修改
     * @param pCategoryId  父分类id，一级分类传 0
     * @param categoryCode 分类编码，修改时可空，表示不修改
     * @param categoryName 分类名称，修改时可空，表示不修改
     */
    @PostMapping("/saveCategory")
    public ResponseVO saveCategory(Integer categoryId, Integer pCategoryId,
                                   String categoryCode, String categoryName) {
        if (categoryId == null) {
            // 新增
            if (pCategoryId == null) {
                throw new BusinessException("父分类不能为空");
            }
            if (StringTools.isEmpty(categoryCode)) {
                throw new BusinessException("分类编码不能为空");
            }
            if (StringTools.isEmpty(categoryName)) {
                throw new BusinessException("分类名称不能为空");
            }
            CategoryInfo codeInfo = categoryInfoService.getCategoryInfoByCategoryCode(categoryCode);
            if (codeInfo != null) {
                throw new BusinessException("分类编码已存在");
            }
            // 同一父分类下取 sort 最大值 + 1
            CategoryInfoQuery query = new CategoryInfoQuery();
            query.setpCategoryId(pCategoryId);
            List<CategoryInfo> siblingList = categoryInfoService.findListByParam(query);
            int maxSort = siblingList.stream()
                    .map(CategoryInfo::getSort)
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo).orElse(0);
            CategoryInfo categoryInfo = new CategoryInfo();
            categoryInfo.setpCategoryId(pCategoryId);
            categoryInfo.setCategoryCode(categoryCode);
            categoryInfo.setCategoryName(categoryName);
            categoryInfo.setSort(maxSort + 1);
            categoryInfoService.add(categoryInfo);
        } else {
            // 修改：分类编码、分类名称可空，表示不修改
            if (StringTools.isEmpty(categoryCode) && StringTools.isEmpty(categoryName)) {
                throw new BusinessException("分类编码和分类名称不能同时为空");
            }
            CategoryInfo categoryInfo = new CategoryInfo();
            if (!StringTools.isEmpty(categoryCode)) {
                CategoryInfo codeInfo = categoryInfoService.getCategoryInfoByCategoryCode(categoryCode);
                if (codeInfo != null && !categoryId.equals(codeInfo.getCategoryId())) {
                    throw new BusinessException("分类编码已存在");
                }
                categoryInfo.setCategoryCode(categoryCode);
            }
            if (!StringTools.isEmpty(categoryName)) {
                categoryInfo.setCategoryName(categoryName);
            }
            if (pCategoryId != null) {
                categoryInfo.setpCategoryId(pCategoryId);
            }
            categoryInfoService.updateCategoryInfoByCategoryId(categoryInfo, categoryId);
        }
        // 更新缓存
        updateCategoryCache();
        return getSuccessResponseVO(null);
    }

    /**
     * 删除分类（包含其下所有二级分类）
     *
     * @param id 分类id
     */
    @PostMapping("/delCategory")
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO delCategory(Integer id) {
        if (id == null) {
            throw new BusinessException("分类id不能为空");
        }
        // 删除该分类下的所有二级分类
        CategoryInfoQuery query = new CategoryInfoQuery();
        query.setpCategoryId(id);
        categoryInfoService.deleteByParam(query);
        // 删除该分类
        categoryInfoService.deleteCategoryInfoByCategoryId(id);
        // 更新缓存
        updateCategoryCache();
        return getSuccessResponseVO(null);
    }

    /**
     * 修改分类排序
     *
     * @param categoryIds 英文逗号分隔的分类id列表，按参数顺序设置排序号
     */
    @PostMapping("/changeSort")
    public ResponseVO changeSort(@NotEmpty String categoryIds) {
        String[] idArray = categoryIds.split(",");
        List<Integer> categoryIdList = new ArrayList<>();
        try {
            for (String id : idArray) {
                categoryIdList.add(Integer.parseInt(id.trim()));
            }
        } catch (NumberFormatException e) {
            throw new BusinessException("分类id格式不正确");
        }
        categoryInfoService.changeSort(categoryIdList);
        // 更新缓存
        updateCategoryCache();
        return getSuccessResponseVO(null);
    }

    /**
     * 重新查询数据库并重建分类缓存树
     */
    public void updateCategoryCache() {
        List<CategoryInfo> categoryInfoList = categoryInfoService.findListByParam(new CategoryInfoQuery());
        redisComponent.saveCategoryList(categoryInfoList);
    }
}
