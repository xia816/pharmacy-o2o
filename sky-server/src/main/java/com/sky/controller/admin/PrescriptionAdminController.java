package com.sky.controller.admin;

import com.sky.context.BaseContext;
import com.sky.dto.PrescriptionAuditDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.PrescriptionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("adminPrescriptionController")
@RequestMapping("/admin/prescription")
@Slf4j
@Api(tags = "B端-处方审核接口")
public class PrescriptionAdminController {

    @Autowired
    private PrescriptionService prescriptionService;

    @GetMapping("/page")
    @ApiOperation("处方分页（status 为空查全部）")
    public Result<PageResult> page(@RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "10") int pageSize,
                                   @RequestParam(required = false) Integer status) {
        return Result.success(prescriptionService.page(status, page, pageSize));
    }

    @PostMapping("/audit")
    @ApiOperation("审核处方（1 通过 2 驳回，驳回必须填原因）")
    public Result audit(@RequestBody PrescriptionAuditDTO dto) {
        prescriptionService.audit(dto, BaseContext.getCurrentId());
        return Result.success();
    }
}
