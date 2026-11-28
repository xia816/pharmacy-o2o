package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MyVoucherVO implements Serializable {

    /** voucher_order 主键（券实例 id） */
    private Long id;

    private Long voucherId;

    private String title;

    private String subTitle;

    private String rules;

    private BigDecimal payValue;

    private BigDecimal actualValue;

    /** 0 普通券 1 秒杀券 */
    private Integer type;

    /** 券实例状态：0 未使用 1 已使用 2 已过期 */
    private Integer status;

    private LocalDateTime createTime;

    /** 券生效时间，空表示不限时 */
    private LocalDateTime beginTime;

    /** 券本身的失效时间，空表示不限时 */
    private LocalDateTime endTime;
}
