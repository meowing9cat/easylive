package com.easylive.entity.enums;


/**
 * 消息阅读状态
 */
public enum MessageReadTypeEnum {

    UNREAD(0, "未读"),
    READ(1, "已读");

    private Integer readType;
    private String desc;

    MessageReadTypeEnum(Integer readType, String desc) {
        this.readType = readType;
        this.desc = desc;
    }

    public Integer getReadType() {
        return readType;
    }

    public String getDesc() {
        return desc;
    }

    public static MessageReadTypeEnum getByReadType(Integer readType) {
        if (readType == null) {
            return null;
        }
        for (MessageReadTypeEnum item : MessageReadTypeEnum.values()) {
            if (item.getReadType().equals(readType)) {
                return item;
            }
        }
        return null;
    }
}
