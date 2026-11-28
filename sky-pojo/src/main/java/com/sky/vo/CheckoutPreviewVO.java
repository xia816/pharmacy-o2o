package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CheckoutPreviewVO implements Serializable {

    private List<CartItemVO> items;

    private BigDecimal totalAmount;

    // 配送费（演示固定 0）
    private BigDecimal deliveryFee;

    // 应付金额（= totalAmount - 默认抵扣，默认不选券时等于 totalAmount）
    private BigDecimal payAmount;

    // 1 营业中 0 已打烊
    private Integer shopOpen;

    private Long storeId;

    private String storeName;

    // 含处方药的订单需要上传处方
    private Boolean needPrescription;

    // 本单可用的券（未使用、未过期、满足门槛），按面额从大到小
    private List<MyVoucherVO> availableVouchers;
}
