package com.sky.mapper;

import com.sky.vo.VoucherVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoucherMapper {

    /** C 端：只查上架且在有效期内的券 */
    List<VoucherVO> list();

    /** B 端：全部券，含下架与过期 */
    List<VoucherVO> listAll();

    /** 单张券基础信息（不含秒杀库存） */
    VoucherVO getById(@Param("id") Long id);

    /**
     * 秒杀券详情：stock / begin_time / end_time 取自 seckill_voucher（即抢购窗口），
     * 与 C 端展示用的「券有效期」是两回事
     */
    VoucherVO getSeckill(@Param("id") Long id);

    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
