package com.sky.mapper;

import com.sky.entity.VoucherOrder;
import com.sky.vo.MyVoucherVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoucherOrderMapper {

    void insert(VoucherOrder voucherOrder);

    /** 我的券：领券记录 join 券模板 */
    List<MyVoucherVO> listByUser(@Param("userId") Long userId);

    /** 下单校验用：券实例基础信息（含 userId / voucherId / status） */
    VoucherOrder getById(@Param("id") Long id);

    /** 核销：0 未使用 → 1 已使用 */
    int markUsed(@Param("id") Long id);

    /** 回滚：已使用 → 未使用 */
    int restore(@Param("id") Long id);
}
