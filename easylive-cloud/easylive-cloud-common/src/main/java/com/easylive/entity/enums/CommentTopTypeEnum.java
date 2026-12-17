package com.easylive.entity.enums;

/**
 * 评论是否置顶
 */
public enum CommentTopTypeEnum {

    NO(0, "否"),
    YES(1, "是");

    private final Integer topType;
    private final String desc;

    CommentTopTypeEnum(Integer topType, String desc) {
        this.topType = topType;
        this.desc = desc;
    }

    public Integer getTopType() {
        return topType;
    }

    public String getDesc() {
        return desc;
    }

    public static CommentTopTypeEnum getByTopType(Integer topType) {
        if (topType == null) {
            return null;
        }
        for (CommentTopTypeEnum item : CommentTopTypeEnum.values()) {
            if (item.getTopType().equals(topType)) {
                return item;
            }
        }
        return null;
    }
}
