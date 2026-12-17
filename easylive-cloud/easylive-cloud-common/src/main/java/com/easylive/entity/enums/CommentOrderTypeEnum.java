package com.easylive.entity.enums;

/**
 * 评论排序类型（loadComment 的 orderType）
 */
public enum CommentOrderTypeEnum {

    NEW(0, "最新", "v.post_time desc"),
    HOT(1, "最热", "v.like_count desc");

    private final Integer orderType;
    private final String desc;
    private final String orderBy;

    CommentOrderTypeEnum(Integer orderType, String desc, String orderBy) {
        this.orderType = orderType;
        this.desc = desc;
        this.orderBy = orderBy;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public String getDesc() {
        return desc;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public static CommentOrderTypeEnum getByOrderType(Integer orderType) {
        if (orderType == null) {
            return null;
        }
        for (CommentOrderTypeEnum item : CommentOrderTypeEnum.values()) {
            if (item.getOrderType().equals(orderType)) {
                return item;
            }
        }
        return null;
    }
}
