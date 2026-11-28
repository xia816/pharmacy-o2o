package com.sky.service.impl;

import com.sky.entity.VoucherOrder;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.VoucherMapper;
import com.sky.mapper.VoucherOrderMapper;
import com.sky.service.SeckillService;
import com.sky.vo.VoucherVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@Slf4j
public class SeckillServiceImpl implements SeckillService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private VoucherMapper voucherMapper;
    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    private DefaultRedisScript<Long> seckillScript;

    @PostConstruct
    public void initScript() {
        seckillScript = new DefaultRedisScript<>();
        seckillScript.setLocation(new ClassPathResource("lua/seckill.lua"));
        seckillScript.setResultType(Long.class);
    }

    private String stockKey(Long id) {
        return "seckill:{" + id + "}:stock";
    }

    private String orderKey(Long id) {
        return "seckill:{" + id + "}:order";
    }

    @Override
    public void preheat(Long voucherId) {
        VoucherVO v = voucherMapper.getSeckill(voucherId);
        if (v == null || v.getStock() == null) {
            throw new OrderBusinessException("秒杀券不存在");
        }
        Boolean absent = stringRedisTemplate.opsForValue()
                .setIfAbsent(stockKey(voucherId), String.valueOf(v.getStock()));
        log.info("预热券 {}：库存 {}（{}）", voucherId, v.getStock(),
                Boolean.TRUE.equals(absent) ? "写入成功" : "已存在，跳过");
    }

    @Override
    public Long claim(Long userId, Long voucherId) {
        if (userId == null) {
            throw new OrderBusinessException("请先登录");
        }
        VoucherVO v = voucherMapper.getById(voucherId);
        if (v == null) {
            throw new OrderBusinessException("券不存在");
        }
        if (v.getStatus() == null || v.getStatus() != 1) {
            throw new OrderBusinessException("该券已下架");
        }

        if (Integer.valueOf(1).equals(v.getType())) {
            return seckill(userId, voucherId);
        }

        // 普通券没有库存竞争，直接落库，靠唯一索引防重复领取
        return createVoucherOrder(userId, voucherId, false);
    }

    @Override
    public Long seckill(Long userId, Long voucherId) {
        if (userId == null) {
            throw new OrderBusinessException("请先登录");
        }
        VoucherVO v = voucherMapper.getSeckill(voucherId);
        if (v == null) {
            throw new OrderBusinessException("券不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (v.getBeginTime() != null && now.isBefore(v.getBeginTime())) {
            throw new OrderBusinessException("活动还没开始");
        }
        if (v.getEndTime() != null && now.isAfter(v.getEndTime())) {
            throw new OrderBusinessException("活动已结束");
        }

        Long result = stringRedisTemplate.execute(
                seckillScript,
                Arrays.asList(stockKey(voucherId), orderKey(voucherId)),
                String.valueOf(userId));

        if (result == null) {
            throw new OrderBusinessException("抢券失败，请重试");
        }
        if (result == 4) {
            preheat(voucherId);
            throw new OrderBusinessException("活动准备中，请再试一次");
        }
        if (result == 3) {
            throw new OrderBusinessException("券已抢光");
        }
        if (result == 2) {
            throw new OrderBusinessException("每人限领一张");
        }

        return createVoucherOrder(userId, voucherId, true);
    }

    /**
     * @param compensateRedis 是否需要回补 Redis 库存
     *                        （秒杀券要，普通券没有走 Redis，补了反而会造出脏 key）
     */
    private Long createVoucherOrder(Long userId, Long voucherId, boolean compensateRedis) {
        try {
            VoucherOrder voucherOrder = VoucherOrder.builder()
                    .userId(userId)
                    .voucherId(voucherId)
                    .status(0)
                    .createTime(LocalDateTime.now())
                    .build();

            voucherOrderMapper.insert(voucherOrder);
            log.info("领券成功：userId={}, voucherId={}, id={}", userId, voucherId, voucherOrder.getId());
            return voucherOrder.getId();

        } catch (DuplicateKeyException e) {
            if (compensateRedis) {
                stringRedisTemplate.opsForValue().increment(stockKey(voucherId));
                stringRedisTemplate.opsForSet().remove(orderKey(voucherId), String.valueOf(userId));
                log.warn("Redis 判重失效，已回补库存：userId={}, voucherId={}", userId, voucherId);
            } else {
                log.warn("重复领取被唯一索引拦截：userId={}, voucherId={}", userId, voucherId);
            }
            throw new OrderBusinessException("您已经领取过这张券");
        }
    }
}
