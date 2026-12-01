package com.easylive.entity.enums;

/**
 * 分P更新状态
 */
public enum UpdateTypeEnum {

    NONE(0, "无更新"),
    UPDATE(1, "有更新");

    private final Integer updateType;
    private final String desc;

    UpdateTypeEnum(Integer updateType, String desc) {
        this.updateType = updateType;
        this.desc = desc;
    }

    public Integer getUpdateType() {
        return updateType;
    }

    public String getDesc() {
        return desc;
    }

    public static UpdateTypeEnum getByUpdateType(Integer updateType) {
        if (updateType == null) {
            return null;
        }
        for (UpdateTypeEnum item : UpdateTypeEnum.values()) {
            if (item.getUpdateType().equals(updateType)) {
                return item;
            }
        }
        return null;
    }
}
