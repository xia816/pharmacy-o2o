package com.sky.service;

public interface SeckillService {

    /** 预热：把 DB 库存写入 Redis（setIfAbsent，不覆盖已扣减的库存） */
    void preheat(Long voucherId);

    /** 秒杀券抢购（走 Redis + Lua） */
    Long seckill(Long userId, Long voucherId);

    /** 通用领取：秒杀券走 Redis，普通券直接落库 */
    Long claim(Long userId, Long voucherId);
}
