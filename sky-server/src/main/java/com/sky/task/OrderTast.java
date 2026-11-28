package com.sky.task;

import com.sky.constant.MessageConstant;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.mapper.CheckoutMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.service.TimeoutOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author 夏可怡
 * @version 1.0
 */
@Component
@Slf4j
public class OrderTast {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private CheckoutMapper checkoutMapper;
    @Autowired
    private TimeoutOrderService timeoutOrderService;
    //处理超时订单方法
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutOrder(){
        log.info("定时处理超时订单：{}", LocalDateTime.now());

        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> list = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, time);

        log.info("命中 {} 单", list == null ? 0 : list.size());
        if (list == null || list.isEmpty()) return;

        for (Orders o : list) {
            try {
                timeoutOrderService.cancelOne(o);   // 跨 bean 调用，事务才生效
            } catch (Exception e) {
                log.error("订单 {} 自动取消失败", o.getNumber(), e);   // 只影响这一单
            }
        }

    }

    @Scheduled(cron = "0 0 1 * * ?")
    public void processDeliveryOrder(){
        log.info("定时处理处于派送中的订单：{}",LocalDateTime.now());

        LocalDateTime localDateTime = LocalDateTime.now().plusMinutes(-60);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, localDateTime);
        if(ordersList != null && ordersList.size() >0){
            for (Orders orders : ordersList) {
                orders.setStatus(Orders.COMPLETED);
                orders.setCancelReason(MessageConstant.QUXIAO_DINGDAN);
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            }
        }

    }
}
