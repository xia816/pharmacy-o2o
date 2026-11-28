package com.sky.mapper;

import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CheckoutMapper {

    /**
     * 条件扣减门店库存，返回影响行数（0 表示库存不足）
     */
    int deductStock(@Param("storeId") Long storeId,
                    @Param("medicineId") Long medicineId,
                    @Param("number") Integer number);

    /**
     * 退回门店库存（订单取消、超时未支付时调用）
     */
    int restoreStock(@Param("storeId") Long storeId,
                     @Param("medicineId") Long medicineId,
                     @Param("number") Integer number);

    void insertOrder(Orders order);

    Orders getByNumber(@Param("number") String number);

    Orders getById(@Param("id") Long id);

    Orders getByPickupCode(@Param("pickupCode") String pickupCode);

    /** AI 客服查订单用：取用户最近一笔订单 */
    Orders getLatestByUser(@Param("userId") Long userId);

    void paySuccess(@Param("number") String number);

    void pickupById(@Param("id") Long id);
}
