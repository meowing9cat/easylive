package com.easylive.entity.enums;

/**
 * 视频搜索结果排序类型
 */
public enum VideoOrderTypeEnum {

    PLAY_COUNT(0, "playCount"),
    BULLET_COMMENT_COUNT(1, "bulletCommentCount"),
    COLLECT_COUNT(2, "collectCount"),
    CREATE_TIME(3, "createTime");

    private final Integer orderType;
    private final String field;

    VideoOrderTypeEnum(Integer orderType, String field) {
        this.orderType = orderType;
        this.field = field;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public String getField() {
        return field;
    }

    /**
     * 根据排序类型（整形）获取对应的ES属性名，type为null时返回null（表示按得分排序）
     */
    public static String getFieldByType(Integer orderType) {
        if (orderType == null) {
            return null;
        }
        for (VideoOrderTypeEnum item : VideoOrderTypeEnum.values()) {
            if (item.getOrderType().equals(orderType)) {
                return item.getField();
            }
        }
        return null;
    }
}
