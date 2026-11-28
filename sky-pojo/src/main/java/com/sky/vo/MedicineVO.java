package com.sky.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class MedicineVO implements Serializable {

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String image;
    private String description;
    private Integer status;        // 0 下架 1 在售
    private Integer rxFlag;        // 0 非处方 1 处方药
    private String spec;
    private String manufacturer;
    private String approvalNo;
    private String efficacy;
    private String usageDesc;      // 用法用量（说明书原文摘要）
    private Integer stock;         // 该门店库存
}
