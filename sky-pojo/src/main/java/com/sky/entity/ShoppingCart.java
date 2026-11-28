package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车（药品清单）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingCart implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //名称
    private String name;

    //用户id
    private Long userId;

    //药品 id（沿用 dish_id）
    private Long dishId;

    //用药组合id
    private Long setmealId;

    //规格备注（未使用）
    private String dishFlavor;

    //数量
    private Integer number;

    //行小计金额（单价 * 数量）
    private BigDecimal amount;

    //图片
    private String image;

    //门店id
    private Long storeId;

    private LocalDateTime createTime;
}
