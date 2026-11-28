package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 药品（沿用 dish 表，保留原表名与字段语义）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dish implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //药品名称
    private String name;

    //药品分类id
    private Long categoryId;

    //价格
    private BigDecimal price;

    //图片
    private String image;

    //描述信息
    private String description;

    //0 下架 1 在售
    private Integer status;

    //是否处方药 0否 1是
    private Integer rxFlag;

    //规格 如 0.5g*24片
    private String spec;

    //生产厂家
    private String manufacturer;

    //批准文号
    private String approvalNo;

    //功效主治
    private String efficacy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;

}
