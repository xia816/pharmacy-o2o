package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VoucherVO implements Serializable {

    private Long id;
    private String title;
    private String subTitle;
    private String rules;
    private BigDecimal payValue;      // 门槛金额
    private BigDecimal actualValue;   // 抵扣金额
    private Integer type;             // 0 普通券 1 秒杀券
    private Integer status;           // 0 下架 1 上架
    private Integer stock;            // 秒杀券剩余库存，普通券为 null
    private LocalDateTime beginTime;  // 券生效时间，空=不限时
    private LocalDateTime endTime;    // 券失效时间，空=不限时
}
