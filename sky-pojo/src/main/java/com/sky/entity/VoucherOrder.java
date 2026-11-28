package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoucherOrder implements Serializable {
    private Long id;
    private Long userId;
    private Long voucherId;
    private Long orderId;      // 关联的药品订单，先不用
    private Integer status;    // 0 未用 1 已用 2 过期
    private LocalDateTime createTime;
}