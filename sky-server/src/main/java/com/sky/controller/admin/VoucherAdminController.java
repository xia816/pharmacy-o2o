package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.VoucherService;
import com.sky.vo.VoucherVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminVoucherController")
@RequestMapping("/admin/voucher")
@Slf4j
@Api(tags = "B端-优惠券管理接口")
public class VoucherAdminController {

    @Autowired
    private VoucherService voucherService;

    @GetMapping("/list")
    @ApiOperation("全部优惠券（含下架）")
    public Result<List<VoucherVO>> list() {
        return Result.success(voucherService.listAll());
    }

    @PutMapping("/status/{status}")
    @ApiOperation("优惠券上架/下架")
    public Result updateStatus(@PathVariable Integer status, Long id) {
        voucherService.updateStatus(id, status);
        return Result.success();
    }
}
