package com.sky.service;

import com.sky.dto.CheckoutSubmitDTO;
import com.sky.vo.CheckoutPreviewVO;
import com.sky.vo.CheckoutResultVO;
import com.sky.vo.OrderDetailVO;

public interface CheckoutService {

    CheckoutPreviewVO preview(Long userId, Long storeId);

    CheckoutResultVO submit(Long userId, CheckoutSubmitDTO dto);

    void pay(Long userId, String orderNumber);

    OrderDetailVO detail(Long userId, Long orderid);
}
