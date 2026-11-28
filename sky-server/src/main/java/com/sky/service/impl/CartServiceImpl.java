package com.sky.service.impl;

import com.sky.entity.ShoppingCart;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.CartMapper;
import com.sky.mapper.MedicineMapper;
import com.sky.service.CartService;
import com.sky.vo.CartItemVO;
import com.sky.vo.MedicineVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Override
    public void add(Long userId, Long medicineId, Long storeId) {
        ShoppingCart exist = cartMapper.getByUserAndDish(userId, medicineId, storeId);
        if (exist != null) {
            MedicineVO existMed = medicineMapper.getById(medicineId, storeId);
            int stock = (existMed == null || existMed.getStock() == null) ? 0 : existMed.getStock();
            int number = exist.getNumber() + 1;
            if (number > stock) {
                throw new ShoppingCartBusinessException("库存不足，本店仅剩 " + stock + " 件");
            }
            BigDecimal unit = unitPrice(exist);
            cartMapper.updateNumber(exist.getId(), number, unit.multiply(BigDecimal.valueOf(number)));
            return;
        }

        MedicineVO med = medicineMapper.getById(medicineId, storeId);
        if (med == null) {
            throw new ShoppingCartBusinessException("药品不存在");
        }
        if (med.getStatus() != null && med.getStatus() != 1) {
            throw new ShoppingCartBusinessException("该药品已下架");
        }
        if (med.getStock() == null || med.getStock() <= 0) {
            throw new ShoppingCartBusinessException("该门店暂无库存");
        }

        ShoppingCart cart = ShoppingCart.builder()
                .name(med.getName())
                .image(med.getImage())
                .userId(userId)
                .dishId(medicineId)
                .number(1)
                .amount(med.getPrice())
                .storeId(storeId)
                .createTime(LocalDateTime.now())
                .build();

        cartMapper.insert(cart);
        log.info("购物车加购：userId={}, medicineId={}, storeId={}", userId, medicineId, storeId);
    }

    @Override
    public void sub(Long userId, Long medicineId, Long storeId) {
        ShoppingCart exist = cartMapper.getByUserAndDish(userId, medicineId, storeId);
        if (exist == null) {
            return;
        }
        if (exist.getNumber() <= 1) {
            cartMapper.deleteById(exist.getId());
            return;
        }
        int number = exist.getNumber() - 1;
        BigDecimal unit = unitPrice(exist);
        cartMapper.updateNumber(exist.getId(), number, unit.multiply(BigDecimal.valueOf(number)));
    }

    @Override
    public List<CartItemVO> list(Long userId, Long storeId) {
        List<CartItemVO> list = cartMapper.listByUser(userId, storeId);
        for (CartItemVO item : list) {
            if (item.getName() != null && !item.getName().isEmpty()) {
                item.setInitial(item.getName().substring(0, 1));
            }
        }
        return list;
    }

    @Override
    public void clean(Long userId) {
        cartMapper.deleteByUser(userId);
    }

    private BigDecimal unitPrice(ShoppingCart cart) {
        if (cart.getNumber() == null || cart.getNumber() == 0) {
            return BigDecimal.ZERO;
        }
        return cart.getAmount().divide(BigDecimal.valueOf(cart.getNumber()), 2, RoundingMode.HALF_UP);
    }
}
