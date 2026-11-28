package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.StoreService;
import com.sky.vo.StoreVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userStoreController")
@RequestMapping("/user/store")
@Api(tags = "C端-门店接口")
public class StoreController {

    @Autowired
    private StoreService storeService;

    @GetMapping("/list")
    @ApiOperation("门店列表")
    public Result<List<StoreVO>> list() {
        return Result.success(storeService.list());
    }
}