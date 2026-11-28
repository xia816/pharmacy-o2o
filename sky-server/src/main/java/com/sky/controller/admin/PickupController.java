package com.sky.controller.admin;

import com.sky.entity.Orders;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.CheckoutMapper;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("adminPickupController")
@RequestMapping("/admin/order")
@Slf4j
@Api(tags = "B端-取药核销接口")
public class PickupController {

    @Autowired
    private CheckoutMapper checkoutMapper;

    @PutMapping("/pickup/{code}")
    @ApiOperation("取药码核销")
    public Result<String> pickup(@PathVariable("code") String code) {
        log.info("取药码核销：{}", code);

        Orders order = checkoutMapper.getByPickupCode(code);
        if (order == null) {
            throw new OrderBusinessException("取药码不存在");
        }
        if (order.getDeliveryType() == null || order.getDeliveryType() != 2) {
            throw new OrderBusinessException("该订单不是到店自取单");
        }
        if (order.getStatus() != 3 && order.getStatus() != 4) {
            throw new OrderBusinessException("订单当前状态不可核销");
        }

        checkoutMapper.pickupById(order.getId());
        log.info("核销成功：orderId={}, number={}", order.getId(), order.getNumber());

        return Result.success(order.getNumber());
    }
}
