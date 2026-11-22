package com.easylive.entity.enums;

/**
 * 用户状态
 */
public enum UserStatusEnum {

    DISABLE(0, "禁用"),
    NORMAL(1, "正常");

    private final Integer status;
    private final String desc;

    UserStatusEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public static UserStatusEnum getByStatus(Integer status) {
        if (status == null) {
            return null;
        }
        for (UserStatusEnum item : UserStatusEnum.values()) {
            if (item.getStatus().equals(status)) {
                return item;
            }
        }
        return null;
    }
}
