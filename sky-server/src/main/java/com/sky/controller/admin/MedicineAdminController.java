package com.sky.controller.admin;

import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.MedicineService;
import com.sky.vo.MedicineVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminMedicineController")
@RequestMapping("/admin/medicine")
@Slf4j
@Api(tags = "B端-药品管理接口")
public class MedicineAdminController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/list")
    @ApiOperation("药品列表（含下架）")
    public Result<List<MedicineVO>> list(@RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") Long storeId) {
        return Result.success(medicineService.listForAdmin(categoryId, keyword, storeId));
    }

    @PostMapping
    @ApiOperation("新增药品")
    public Result save(@RequestBody Dish dish) {
        medicineService.save(dish);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改药品")
    public Result update(@RequestBody Dish dish) {
        medicineService.update(dish);
        return Result.success();
    }

    @PutMapping("/status/{status}")
    @ApiOperation("药品上架/下架")
    public Result updateStatus(@PathVariable Integer status, Long id) {
        medicineService.updateStatus(id, status);
        return Result.success();
    }
}
