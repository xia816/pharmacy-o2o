package com.sky.vo;

import com.sky.entity.OrderDetail;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author 夏可怡
 * @version 1.0
 */
@Data
public class OrderDetailVO {
    //用户id
    private Long id;
    //订单号
    private String number;
    //订单状态
    private Integer status;
    //下单时间
    private LocalDateTime orderTime;
    //实付金额
    private BigDecimal amount;
    //配送/自取
    private Integer deliveryType;
    //自取才有，可能为 null 取件码
    private String pickupCode;
    //收货人或取药人信息
    private String phone;
    private String address;
    private String consignee;   // 收货人 / 取药人姓名
    private String remark;

    private List<OrderDetail> orderDetailList;
}
