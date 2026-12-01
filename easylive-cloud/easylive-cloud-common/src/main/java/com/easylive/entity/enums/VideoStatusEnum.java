package com.easylive.entity.enums;

/**
 * 视频状态
 */
public enum VideoStatusEnum {

    TRANSFERRING(0, "转码中"),
    TRANSFER_FAIL(1, "转码失败"),
    PENDING_AUDIT(2, "待审核"),
    AUDIT_PASS(3, "审核成功"),
    AUDIT_FAIL(4, "审核失败");

    private final Integer status;
    private final String desc;

    VideoStatusEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public static VideoStatusEnum getByStatus(Integer status) {
        if (status == null) {
            return null;
        }
        for (VideoStatusEnum item : VideoStatusEnum.values()) {
            if (item.getStatus().equals(status)) {
                return item;
            }
        }
        return null;
    }
}
