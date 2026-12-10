package com.easylive.entity.enums;


public enum MessageTypeEnum {
    SYS(0, "系统消息"),
    LIKE(1, "点赞"),
    COLLECTION(2, "收藏"),
    COMMENT(3, "评论"),
    COIN(4, "投币");
    private Integer type;
    private String desc;

    MessageTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static MessageTypeEnum getByType(Integer type) {
        for (MessageTypeEnum statusEnum : MessageTypeEnum.values()) {
            if (statusEnum.getType().equals(type)) {
                return statusEnum;
            }
        }
        return null;
    }
}