package com.sky.service;

import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.mapper.CheckoutMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.VoucherOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class TimeoutOrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private CheckoutMapper checkoutMapper;
    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void cancelOne(Orders order) {
        Long storeId = order.getStoreId();

        if (storeId == null) {
            // 历史订单没有门店 id：跳过退库存，但订单必须照常取消
            log.warn("订单 {} 缺少门店 id，跳过库存回退", order.getNumber());
        } else {
            List<OrderDetail> details = orderDetailMapper.getByOrderId(order.getId());
            for (OrderDetail detail : details) {
                if (detail.getDishId() == null) {
                    log.warn("订单 {} 明细 {} 缺少药品 id，跳过", order.getNumber(), detail.getId());
                    continue;
                }
                int rows = checkoutMapper.restoreStock(storeId, detail.getDishId(), detail.getNumber());
                if (rows == 0) {
                    log.warn("订单 {} 药品 {} 库存回退影响 0 行，检查门店库存记录是否存在",
                            order.getNumber(), detail.getDishId());
                }
            }
            log.info("订单 {} 超时自动取消，回退 {} 条库存", order.getNumber(), details.size());
        }

        // 回滚优惠券
        if (order.getVoucherOrderId() != null) {
            int rows = voucherOrderMapper.restore(order.getVoucherOrderId());
            log.info("订单 {} 回滚优惠券 {}（{}）", order.getNumber(), order.getVoucherOrderId(),
                    rows > 0 ? "成功" : "券已不是已使用状态，跳过");
        }

        order.setStatus(Orders.CANCELLED);
        order.setCancelReason("订单超时，自动取消");
        order.setCancelTime(LocalDateTime.now());
        orderMapper.update(order);
    }
}
