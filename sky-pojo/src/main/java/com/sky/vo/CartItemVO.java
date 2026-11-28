package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CartItemVO implements Serializable {

    private Long id;
    private Long medicineId;
    private String name;
    private String image;
    private BigDecimal price;      // 单价
    private BigDecimal amount;     // 行小计
    private Integer number;
    private Integer rxFlag;
    private String spec;
    private Integer stock;         // 该门店当前库存
    private Long storeId;
    private String initial;        // 首字，前端占位图用（可选）
}
