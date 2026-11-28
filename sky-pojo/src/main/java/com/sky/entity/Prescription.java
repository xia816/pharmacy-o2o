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
public class Prescription implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 上传用户
    private Long userId;

    // 处方图片路径
    private String image;

    // 0 待审核 1 通过 2 驳回
    private Integer status;

    // 审核意见（驳回时必填）
    private String auditRemark;

    // 审核药师
    private Long auditorId;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;
}
