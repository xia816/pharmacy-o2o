package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.result.Result;
import com.sky.service.PrescriptionService;
import com.sky.vo.PrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController("userPrescriptionController")
@RequestMapping("/user/prescription")
@Slf4j
@Api(tags = "C端-处方接口")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @PostMapping
    @ApiOperation("提交处方（image 为上传接口返回的路径）")
    public Result<Long> submit(@RequestBody Map<String, String> body) {
        Long userId = BaseContext.getCurrentId();
        String image = body.get("image");
        return Result.success(prescriptionService.upload(userId, image));
    }

    @GetMapping("/{id}")
    @ApiOperation("查询处方审核状态")
    public Result<PrescriptionVO> detail(@PathVariable Long id) {
        Long userId = BaseContext.getCurrentId();
        PrescriptionVO vo = prescriptionService.detail(id);
        if (!userId.equals(vo.getUserId())) {
            return Result.error("处方不存在");
        }
        return Result.success(vo);
    }
}
