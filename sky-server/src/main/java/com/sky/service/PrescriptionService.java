package com.sky.service;

import com.sky.dto.PrescriptionAuditDTO;
import com.sky.entity.Prescription;
import com.sky.result.PageResult;
import com.sky.vo.PrescriptionVO;

public interface PrescriptionService {

    /** 上传处方，返回处方 id */
    Long upload(Long userId, String image);

    /** 查询处方（含审核状态） */
    Prescription getById(Long id);

    PrescriptionVO detail(Long id);

    /** 药师工作台：按状态分页 */
    PageResult page(Integer status, int page, int pageSize);

    /** 审核 */
    void audit(PrescriptionAuditDTO dto, Long auditorId);
}
