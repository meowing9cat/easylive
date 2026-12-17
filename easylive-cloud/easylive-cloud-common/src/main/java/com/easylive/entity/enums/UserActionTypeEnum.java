package com.easylive.entity.enums;

/**
 * 用户行为类型（user_action.action_type）
 */
public enum UserActionTypeEnum {

    COMMENT_LIKE(0, "评论点赞"),
    COMMENT_HATE(1, "评论点踩"),
    VIDEO_LIKE(2, "视频点赞"),
    VIDEO_COLLECT(3, "视频收藏"),
    VIDEO_COIN(4, "视频投币");

    private final Integer actionType;
    private final String desc;

    UserActionTypeEnum(Integer actionType, String desc) {
        this.actionType = actionType;
        this.desc = desc;
    }

    public Integer getActionType() {
        return actionType;
    }

    public String getDesc() {
        return desc;
    }

    public static UserActionTypeEnum getByActionType(Integer actionType) {
        if (actionType == null) {
            return null;
        }
        for (UserActionTypeEnum item : UserActionTypeEnum.values()) {
            if (item.getActionType().equals(actionType)) {
                return item;
            }
        }
        return null;
    }
}
