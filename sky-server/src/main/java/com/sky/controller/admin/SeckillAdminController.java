package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.SeckillService;
import com.sky.vo.VoucherVO;
import com.sky.mapper.VoucherMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminSeckillController")
@RequestMapping("/admin/seckill")
@Slf4j
@Api(tags = "B端-秒杀券预热接口")
public class SeckillAdminController {

    @Autowired
    private SeckillService seckillService;

    @Autowired
    private VoucherMapper voucherMapper;

    @PostMapping("/preheat/{voucherId}")
    @ApiOperation("预热指定秒杀券（把 DB 库存写入 Redis）")
    public Result preheatOne(@PathVariable Long voucherId) {
        seckillService.preheat(voucherId);
        return Result.success();
    }

    @PostMapping("/preheat")
    @ApiOperation("预热全部进行中的秒杀券")
    public Result preheatAll() {
        List<VoucherVO> list = voucherMapper.list();
        int count = 0;
        for (VoucherVO v : list) {
            if (Integer.valueOf(1).equals(v.getType())) {
                seckillService.preheat(v.getId());
                count++;
            }
        }
        log.info("批量预热完成，共 {} 张秒杀券", count);
        return Result.success(count);
    }
}
