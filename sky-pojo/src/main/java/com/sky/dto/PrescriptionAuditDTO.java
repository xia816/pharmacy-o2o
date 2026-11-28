package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class PrescriptionAuditDTO implements Serializable {

    private Long id;

    // 1 通过 2 驳回
    private Integer status;

    // 驳回原因
    private String auditRemark;
}
