package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.dto.PrescriptionAuditDTO;
import com.sky.entity.Prescription;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.PrescriptionMapper;
import com.sky.result.PageResult;
import com.sky.service.PrescriptionService;
import com.sky.vo.PrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Override
    public Long upload(Long userId, String image) {
        if (image == null || image.trim().isEmpty()) {
            throw new OrderBusinessException("请先上传处方图片");
        }
        Prescription p = Prescription.builder()
                .userId(userId)
                .image(image)
                .status(0)
                .createTime(LocalDateTime.now())
                .build();
        prescriptionMapper.insert(p);
        log.info("处方上传：userId={}, id={}", userId, p.getId());
        return p.getId();
    }

    @Override
    public Prescription getById(Long id) {
        return prescriptionMapper.getById(id);
    }

    @Override
    public PrescriptionVO detail(Long id) {
        Prescription p = prescriptionMapper.getById(id);
        if (p == null) {
            throw new OrderBusinessException("处方不存在");
        }
        PrescriptionVO vo = new PrescriptionVO();
        BeanUtils.copyProperties(p, vo);
        return vo;
    }

    @Override
    public PageResult page(Integer status, int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        Page<Prescription> result = prescriptionMapper.list(status);
        return new PageResult(result.getTotal(), result.getResult());
    }

    @Override
    public void audit(PrescriptionAuditDTO dto, Long auditorId) {
        if (dto.getStatus() == null || (dto.getStatus() != 1 && dto.getStatus() != 2)) {
            throw new OrderBusinessException("审核结果只能是通过或驳回");
        }
        if (dto.getStatus() == 2 && (dto.getAuditRemark() == null || dto.getAuditRemark().trim().isEmpty())) {
            throw new OrderBusinessException("驳回时必须填写原因");
        }

        Prescription p = prescriptionMapper.getById(dto.getId());
        if (p == null) {
            throw new OrderBusinessException("处方不存在");
        }
        if (p.getStatus() != 0) {
            throw new OrderBusinessException("该处方已审核，请勿重复操作");
        }

        prescriptionMapper.audit(dto.getId(), dto.getStatus(), dto.getAuditRemark(), auditorId);
        log.info("处方审核：id={}, status={}, auditor={}", dto.getId(), dto.getStatus(), auditorId);
    }
}
