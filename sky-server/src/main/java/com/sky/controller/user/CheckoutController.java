package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.dto.CheckoutPayDTO;
import com.sky.dto.CheckoutSubmitDTO;
import com.sky.result.Result;
import com.sky.service.CheckoutService;
import com.sky.vo.CheckoutPreviewVO;
import com.sky.vo.CheckoutResultVO;
import com.sky.vo.OrderDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("userCheckoutController")
@RequestMapping("/user/checkout")
@Slf4j
@Api(tags = "C端-结算接口")
public class CheckoutController {

    @Autowired
    private CheckoutService checkoutService;

    @GetMapping("/preview")
    @ApiOperation("确认订单页数据")
    public Result<CheckoutPreviewVO> preview(@RequestParam(defaultValue = "1") Long storeId) {
        return Result.success(checkoutService.preview(BaseContext.getCurrentId(), storeId));
    }

    @PostMapping("/submit")
    @ApiOperation("提交订单")
    public Result<CheckoutResultVO> submit(@RequestBody CheckoutSubmitDTO dto) {
        log.info("提交订单：{}", dto);
        return Result.success(checkoutService.submit(BaseContext.getCurrentId(), dto));
    }

    @PutMapping("/pay")
    @ApiOperation("模拟支付")
    public Result pay(@RequestBody CheckoutPayDTO dto) {
        checkoutService.pay(BaseContext.getCurrentId(), dto.getOrderNumber());
        return Result.success();
    }
    @GetMapping("/detail/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id){
        log.info("查询订单 id ={}",id);
        return Result.success(checkoutService.detail(BaseContext.getCurrentId(),id));
    }
}
