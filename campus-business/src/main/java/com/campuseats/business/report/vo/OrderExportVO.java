package com.campuseats.business.report.vo;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单导出VO
 */
@Data
public class OrderExportVO {

    @Excel(name = "订单编号", sort = 0)
    private String orderNo;

    @Excel(name = "店铺名称", sort = 1)
    private String shopName;

    @Excel(name = "联系人", sort = 2)
    private String contactName;

    @Excel(name = "联系电话", sort = 3)
    private String contactPhone;

    @Excel(name = "配送地址", sort = 4, width = 30)
    private String deliveryAddress;

    @Excel(name = "商品总金额", sort = 5)
    private BigDecimal totalAmount;

    @Excel(name = "实付金额", sort = 6)
    private BigDecimal payAmount;

    @Excel(name = "配送费", sort = 7)
    private BigDecimal deliveryFee;

    @Excel(name = "优惠金额", sort = 8)
    private BigDecimal discountAmount;

    @Excel(name = "订单状态", sort = 9, readConverterExp = "0=待支付,1=已支付,2=商家接单,3=配送中,4=已完成,5=已取消,6=已退款")
    private String status;

    @Excel(name = "创建时间", sort = 10, width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Excel(name = "备注", sort = 11, width = 30)
    private String remark;
}
