package com.sky.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalTime;

@Data
public class StoreVO implements Serializable {
    private Long id;
    private String name;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String phone;
    private LocalTime openTime;
    private LocalTime closeTime;
    private Integer status;
}