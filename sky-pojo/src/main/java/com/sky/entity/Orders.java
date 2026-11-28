package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    // 订单状态常量
    public static final int PENDING_PAYMENT = 1;
    public static final int TO_BE_CONFIRMED = 2;
    public static final int CONFIRMED = 3;
    public static final int DELIVERY_IN_PROGRESS = 4;
    public static final int COMPLETED = 5;
    public static final int CANCELLED = 6;

    // 支付状态常量
    public static final int UN_PAID = 0;
    public static final int PAID = 1;
    public static final int REFUND = 2;

    //订单状态 1待付款 2待接单 3已接单 4配送中/待取药 5已完成 6已取消
    private Long id;
    private String number;
    private Integer status;
    private Long userId;
    private Long addressBookId;
    private LocalDateTime orderTime;
    private LocalDateTime checkoutTime;
    private Integer payMethod;
    private Integer payStatus;
    private BigDecimal amount;
    private String remark;
    private String userName;
    private String phone;
    private String address;
    private String consignee;
    private String cancelReason;
    private String rejectionReason;
    private LocalDateTime cancelTime;
    private LocalDateTime estimatedDeliveryTime;
    private Integer deliveryStatus;
    private LocalDateTime deliveryTime;
    private int packAmount;
    private int tablewareNumber;
    private Integer tablewareStatus;

    // ------- 药店扩展字段 -------
    //1配送 2到店自取
    private Integer deliveryType;
    //履约门店
    private Long storeId;
    //处方id
    private Long prescriptionId;
    //使用的券（券模板 id）
    private Long voucherId;
    //使用的券实例 id（voucher_order.id，用于回滚）
    private Long voucherOrderId;
    //券抵扣
    private BigDecimal discountAmount;
    //取药码（自取单）
    private String pickupCode;
    //核销时间
    private LocalDateTime pickupTime;
}
