package com.easylive.entity.enums;

/**
 * 视频推荐状态
 */
public enum VideoRecommendTypeEnum {

    NOT_RECOMMEND(0, "未推荐"),
    RECOMMEND(1, "已推荐");

    private final Integer recommendType;
    private final String desc;

    VideoRecommendTypeEnum(Integer recommendType, String desc) {
        this.recommendType = recommendType;
        this.desc = desc;
    }

    public Integer getRecommendType() {
        return recommendType;
    }

    public String getDesc() {
        return desc;
    }

    public static VideoRecommendTypeEnum getByRecommendType(Integer recommendType) {
        if (recommendType == null) {
            return null;
        }
        for (VideoRecommendTypeEnum item : VideoRecommendTypeEnum.values()) {
            if (item.getRecommendType().equals(recommendType)) {
                return item;
            }
        }
        return null;
    }
}
