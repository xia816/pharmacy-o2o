package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResultVO implements Serializable {

    private Long orderId;

    private String orderNumber;

    // 自取单才有
    private String pickupCode;

    private BigDecimal payAmount;
}
