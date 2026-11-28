package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.result.Result;
import com.sky.service.SeckillService;
import com.sky.service.VoucherService;
import com.sky.vo.MyVoucherVO;
import com.sky.vo.VoucherVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("userVoucherController")
@RequestMapping("/user/voucher")
@Slf4j
@Api(tags = "C端-优惠券接口")
public class VoucherController {

    @Autowired
    private VoucherService voucherService;

    @Autowired
    private SeckillService seckillService;

    @GetMapping("/list")
    @ApiOperation("可领取的优惠券列表")
    public Result<List<VoucherVO>> list() {
        return Result.success(voucherService.list());
    }

    @PostMapping("/claim/{id}")
    @ApiOperation("领取优惠券（秒杀券走 Redis，普通券直接落库）")
    public Result<Long> claim(@PathVariable Long id) {
        Long userId = BaseContext.getCurrentId();
        log.info("领券：userId={}, voucherId={}", userId, id);
        return Result.success(seckillService.claim(userId, id));
    }

    @GetMapping("/my")
    @ApiOperation("我的券（status：0 未使用 1 已使用 2 已过期，不传查全部）")
    public Result<List<MyVoucherVO>> my(@RequestParam(required = false) Integer status) {
        return Result.success(voucherService.my(BaseContext.getCurrentId(), status));
    }
}
