package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import com.sky.vo.CartItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface CartMapper {

    ShoppingCart getByUserAndDish(@Param("userId") Long userId,
                                  @Param("dishId") Long dishId,
                                  @Param("storeId") Long storeId);

    void insert(ShoppingCart cart);

    void updateNumber(@Param("id") Long id,
                      @Param("number") Integer number,
                      @Param("amount") BigDecimal amount);

    void deleteById(@Param("id") Long id);

    void deleteByUser(@Param("userId") Long userId);

    List<CartItemVO> listByUser(@Param("userId") Long userId, @Param("storeId") Long storeId);
}
