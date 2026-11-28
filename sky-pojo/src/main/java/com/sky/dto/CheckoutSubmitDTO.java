package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CheckoutSubmitDTO implements Serializable {

    private Long storeId;

    // 1 配送 2 自取
    private Integer deliveryType;

    // 配送信息（自取时可为空）
    private String consignee;
    private String phone;
    private String address;

    private String remark;

    // 1 微信 2 支付宝（模拟支付，仅记录）
    private Integer payMethod;

    // 处方 id（订单含处方药时必填，且必须已审核通过）
    private Long prescriptionId;

    // 使用的券实例 id（voucher_order.id），不是券模板 id
    private Long voucherOrderId;
}
