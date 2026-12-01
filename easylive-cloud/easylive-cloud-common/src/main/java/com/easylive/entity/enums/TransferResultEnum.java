package com.easylive.entity.enums;

/**
 * 分P转码状态
 */
public enum TransferResultEnum {

    TRANSFERRING(0, "转码中"),
    SUCCESS(1, "转码成功"),
    FAIL(2, "转码失败");

    private final Integer transferResult;
    private final String desc;

    TransferResultEnum(Integer transferResult, String desc) {
        this.transferResult = transferResult;
        this.desc = desc;
    }

    public Integer getTransferResult() {
        return transferResult;
    }

    public String getDesc() {
        return desc;
    }

    public static TransferResultEnum getByTransferResult(Integer transferResult) {
        if (transferResult == null) {
            return null;
        }
        for (TransferResultEnum item : TransferResultEnum.values()) {
            if (item.getTransferResult().equals(transferResult)) {
                return item;
            }
        }
        return null;
    }
}
