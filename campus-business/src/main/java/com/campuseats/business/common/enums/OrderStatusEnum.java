package com.campuseats.business.common.enums;

import lombok.Getter;

/**
 * 订单状态枚举
 * <p>
 * 0=待支付, 1=已支付, 2=商家接单, 3=配送中, 4=已完成, 5=已取消, 6=已退款
 */
@Getter
public enum OrderStatusEnum {

    PENDING_PAY("0", "待支付"),
    PAID("1", "已支付"),
    ACCEPTED("2", "商家接单"),
    DELIVERING("3", "配送中"),
    COMPLETED("4", "已完成"),
    CANCELLED("5", "已取消"),
    REFUNDED("6", "已退款");

    private final String code;
    private final String desc;

    OrderStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据 status code 获取枚举实例
     *
     * @param code 状态编码 (e.g. "0", "1")
     * @return 对应的 OrderStatusEnum
     * @throws IllegalArgumentException 若 code 无效
     */
    public static OrderStatusEnum fromCode(String code) {
        for (OrderStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的订单状态: " + code);
    }

    public boolean isTerminal() {
        return this == CANCELLED || this == REFUNDED || this == COMPLETED;
    }
}
