package com.sky.task;

import com.sky.mapper.VoucherMapper;
import com.sky.service.SeckillService;
import com.sky.vo.VoucherVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时预热秒杀券库存到 Redis。
 * 预热内部用 setIfAbsent，所以重启不会覆盖已扣减的库存。
 */
@Component
@Slf4j
public class SeckillPreheatRunner implements ApplicationRunner {

    @Autowired
    private SeckillService seckillService;

    @Autowired
    private VoucherMapper voucherMapper;

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<VoucherVO> list = voucherMapper.list();
            int count = 0;
            for (VoucherVO v : list) {
                if (Integer.valueOf(1).equals(v.getType())) {
                    try {
                        seckillService.preheat(v.getId());
                        count++;
                    } catch (Exception e) {
                        log.warn("预热券 {} 失败：{}", v.getId(), e.getMessage());
                    }
                }
            }
            log.info("启动预热完成，秒杀券 {} 张", count);
        } catch (Exception e) {
            log.warn("启动预热异常：{}", e.getMessage());
        }
    }
}
