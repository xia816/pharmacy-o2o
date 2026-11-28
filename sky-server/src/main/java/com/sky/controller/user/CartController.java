package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.dto.CartDTO;
import com.sky.result.Result;
import com.sky.service.CartService;
import com.sky.vo.CartItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("userCartController")
@RequestMapping("/user/cart")
@Slf4j
@Api(tags = "C端-购物车接口")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    @ApiOperation("加入购物车")
    public Result add(@RequestBody CartDTO cartDTO) {
        Long userId = BaseContext.getCurrentId();
        Long storeId = cartDTO.getStoreId() == null ? 1L : cartDTO.getStoreId();
        cartService.add(userId, cartDTO.getMedicineId(), storeId);
        return Result.success();
    }

    @PostMapping("/sub")
    @ApiOperation("减少一件")
    public Result sub(@RequestBody CartDTO cartDTO) {
        Long userId = BaseContext.getCurrentId();
        Long storeId = cartDTO.getStoreId() == null ? 1L : cartDTO.getStoreId();
        cartService.sub(userId, cartDTO.getMedicineId(), storeId);
        return Result.success();
    }

    @GetMapping("/list")
    @ApiOperation("购物车列表")
    public Result<List<CartItemVO>> list(@RequestParam(defaultValue = "1") Long storeId) {
        Long userId = BaseContext.getCurrentId();
        return Result.success(cartService.list(userId, storeId));
    }

    @DeleteMapping("/clean")
    @ApiOperation("清空购物车")
    public Result clean() {
        cartService.clean(BaseContext.getCurrentId());
        return Result.success();
    }
}
