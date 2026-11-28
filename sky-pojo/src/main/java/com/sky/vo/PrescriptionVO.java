package com.sky.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class PrescriptionVO implements Serializable {

    private Long id;
    private Long userId;
    private String image;
    private Integer status;
    private String auditRemark;
    private Long auditorId;
    private LocalDateTime auditTime;
    private LocalDateTime createTime;
}
