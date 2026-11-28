package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.MedicineService;
import com.sky.vo.MedicineVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("userMedicineController")
@RequestMapping("/user/medicine")
@Slf4j
@Api(tags = "C端-药品浏览接口")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/list")
    @ApiOperation("药品列表（按分类/关键字，带门店库存）")
    public Result<List<MedicineVO>> list(@RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") Long storeId) {
        return Result.success(medicineService.list(categoryId, keyword, storeId));
    }

    @GetMapping("/{id}")
    @ApiOperation("药品详情")
    public Result<MedicineVO> detail(@PathVariable Long id,
                                     @RequestParam(defaultValue = "1") Long storeId) {
        return Result.success(medicineService.getById(id, storeId));
    }
}