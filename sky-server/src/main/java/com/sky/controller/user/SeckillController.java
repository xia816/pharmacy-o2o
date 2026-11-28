package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.result.Result;
import com.sky.service.SeckillService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("userSeckillController")
@RequestMapping("/user/seckill")
@Slf4j
@Api(tags = "C端-抢券接口")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    @PostMapping("/{voucherId}")
    @ApiOperation("抢秒杀券")
    public Result<Long> seckill(@PathVariable Long voucherId) {
        Long userId = BaseContext.getCurrentId();
        log.info("抢券：userId={}, voucherId={}", userId, voucherId);
        return Result.success(seckillService.seckill(userId, voucherId));
    }
}
