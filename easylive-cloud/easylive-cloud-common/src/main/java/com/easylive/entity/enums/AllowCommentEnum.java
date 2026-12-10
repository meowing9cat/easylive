package com.easylive.entity.enums;

/**
 * 是否允许发评论
 */
public enum AllowCommentEnum {

    NO(0, "否"),
    YES(1, "是");

    private final Integer allowComment;
    private final String desc;

    AllowCommentEnum(Integer allowComment, String desc) {
        this.allowComment = allowComment;
        this.desc = desc;
    }

    public Integer getAllowComment() {
        return allowComment;
    }

    public String getDesc() {
        return desc;
    }

    public static AllowCommentEnum getByAllowComment(Integer allowComment) {
        if (allowComment == null) {
            return null;
        }
        for (AllowCommentEnum item : AllowCommentEnum.values()) {
            if (item.getAllowComment().equals(allowComment)) {
                return item;
            }
        }
        return null;
    }
}
