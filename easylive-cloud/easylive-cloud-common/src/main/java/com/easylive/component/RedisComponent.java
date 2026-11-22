package com.easylive.component;

import com.easylive.entity.constants.Constants;
import com.easylive.entity.dto.UserInfoRedisDto;
import com.easylive.entity.po.CategoryInfo;
import com.easylive.redis.RedisUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class RedisComponent {
    @Resource
    private RedisUtils redisUtils;

    /**
     * 保存验证码：“前缀:验证码token-验证码答案”，有效期5分钟
     *
     * @param checkCode 验证码答案
     * @return 验证码 token
     */
    public String saveCheckCode(String checkCode) {
        String checkCodeToken = UUID.randomUUID().toString().replace("-", "");
        redisUtils.setex(Constants.REDIS_KEY_CHECK_CODE + checkCodeToken, checkCode, 5 * Constants.ONE_MINUTE_MILLISECOND);
        return checkCodeToken;
    }

    /**
     * 根据 token 获取验证码答案
     */
    public String getCheckCode(String checkCodeToken) {
        return (String) redisUtils.get(Constants.REDIS_KEY_CHECK_CODE + checkCodeToken);
    }

    /**
     * 根据 token 删除验证码
     */
    public void deleteCheckCode(String checkCodeToken) {
        redisUtils.delete(Constants.REDIS_KEY_CHECK_CODE + checkCodeToken);
    }

    /**
     * 生成登录 token，保存 token - 用户信息，并回填 token 与失效时间
     *
     * @param userInfoRedisDto 用户信息
     * @return 登录 token
     */
    public String saveTokenUserInfo(UserInfoRedisDto userInfoRedisDto) {
        String token = UUID.randomUUID().toString().replace("-", "");
        userInfoRedisDto.setToken(token);
        userInfoRedisDto.setExpireAt(System.currentTimeMillis() + Constants.LOGIN_TOKEN_EXPIRE);
        redisUtils.setex(Constants.REDIS_KEY_TOKEN_USER_INFO + token, userInfoRedisDto, Constants.LOGIN_TOKEN_EXPIRE);
        return token;
    }

    /**
     * 根据 token 获取登录用户信息
     *
     * @param token 登录 token
     * @return 用户信息，不存在时返回 null
     */
    public UserInfoRedisDto getTokenUserInfo(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return (UserInfoRedisDto) redisUtils.get(Constants.REDIS_KEY_TOKEN_USER_INFO + token);
    }

    /**
     * 保存分类缓存：构建二级树结构（二级分类只出现在一级分类的 children 中），不自动过期
     *
     * @param categoryInfoList 数据库中的全部分类
     */
    public void saveCategoryList(List<CategoryInfo> categoryInfoList) {
        List<CategoryInfo> firstLevelList = new ArrayList<>();
        Map<Integer, List<CategoryInfo>> childrenMap = new HashMap<>();
        if (categoryInfoList != null) {
            for (CategoryInfo categoryInfo : categoryInfoList) {
                if (Constants.CATEGORY_TOP_PARENT_ID.equals(categoryInfo.getpCategoryId())) {
                    categoryInfo.setChildren(new ArrayList<>());
                    firstLevelList.add(categoryInfo);
                } else {
                    childrenMap.computeIfAbsent(categoryInfo.getpCategoryId(), k -> new ArrayList<>()).add(categoryInfo);
                }
            }
        }
        for (CategoryInfo firstLevel : firstLevelList) {
            List<CategoryInfo> children = childrenMap.get(firstLevel.getCategoryId());
            if (children != null) {
                children.sort(Comparator.comparing(CategoryInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
                firstLevel.setChildren(children);
            }
        }
        firstLevelList.sort(Comparator.comparing(CategoryInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
        redisUtils.set(Constants.REDIS_KEY_CATEGORY_LIST, firstLevelList);
    }

    /**
     * 获取分类缓存（二级树结构）
     */
    public List<CategoryInfo> getCategoryList() {
        return (List<CategoryInfo>) redisUtils.get(Constants.REDIS_KEY_CATEGORY_LIST);
    }
}

