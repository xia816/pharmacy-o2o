package com.sky.service;

import com.sky.vo.CartItemVO;

import java.util.List;

public interface CartService {

    void add(Long userId, Long medicineId, Long storeId);

    void sub(Long userId, Long medicineId, Long storeId);

    List<CartItemVO> list(Long userId, Long storeId);

    void clean(Long userId);
}
