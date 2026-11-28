package com.sky.controller.admin;

import com.sky.entity.AiFaq;
import com.sky.mapper.AiFaqMapper;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminAiFaqController")
@RequestMapping("/admin/ai/faq")
@Slf4j
@Api(tags = "B端-AI常见问题维护")
public class AiFaqAdminController {

    @Autowired
    private AiFaqMapper faqMapper;

    @GetMapping("/list")
    @ApiOperation("FAQ 列表")
    public Result<List<AiFaq>> list(@RequestParam(required = false) String category) {
        return Result.success(faqMapper.listByCategory(category));
    }

    @PostMapping
    @ApiOperation("新增 FAQ")
    public Result save(@RequestBody AiFaq faq) {
        faqMapper.insert(faq);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("修改 FAQ")
    public Result update(@RequestBody AiFaq faq) {
        faqMapper.update(faq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除 FAQ")
    public Result delete(@PathVariable Long id) {
        faqMapper.deleteById(id);
        return Result.success();
    }
}
