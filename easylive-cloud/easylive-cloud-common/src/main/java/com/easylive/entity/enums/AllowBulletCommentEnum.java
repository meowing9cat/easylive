package com.easylive.entity.enums;

/**
 * 是否允许发弹幕
 */
public enum AllowBulletCommentEnum {

    NO(0, "否"),
    YES(1, "是");

    private final Integer allowBulletComment;
    private final String desc;

    AllowBulletCommentEnum(Integer allowBulletComment, String desc) {
        this.allowBulletComment = allowBulletComment;
        this.desc = desc;
    }

    public Integer getAllowBulletComment() {
        return allowBulletComment;
    }

    public String getDesc() {
        return desc;
    }

    public static AllowBulletCommentEnum getByAllowBulletComment(Integer allowBulletComment) {
        if (allowBulletComment == null) {
            return null;
        }
        for (AllowBulletCommentEnum item : AllowBulletCommentEnum.values()) {
            if (item.getAllowBulletComment().equals(allowBulletComment)) {
                return item;
            }
        }
        return null;
    }
}
