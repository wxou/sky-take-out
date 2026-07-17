package com.freshgo.controller.admin;


import com.freshgo.dto.ProductCategoryDTO;
import com.freshgo.dto.ProductCategoryPageQueryDTO;
import com.freshgo.entity.ProductCategory;
import com.freshgo.result.PageResult;
import com.freshgo.result.Result;
import com.freshgo.service.ProductCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 分类管理
 */
@RestController("adminCategoryController")
@RequestMapping({"/admin/product-category", "/admin/category"})
@Slf4j
@Api(tags = "分类管理接口")
@Validated
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService categoryService;

    /**
     * 新增分类
     * @param  categoryDTO
     * @return
     */
    @PostMapping
    @ApiOperation(value = "新增分类")
    public Result save(@RequestBody @Valid ProductCategoryDTO categoryDTO){
        log.info("新增分类：{}",categoryDTO);
        categoryService.save(categoryDTO);
        return Result.success();
    }

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "分类分页查询")
    public Result<PageResult> page(@Valid ProductCategoryPageQueryDTO categoryPageQueryDTO){
        log.info("分类分页查询: {}", categoryPageQueryDTO);
        PageResult pageResult = categoryService.pageQuery(categoryPageQueryDTO);
        return Result.success(pageResult);
    }


    /**
     * 根据id删除分类
     * @param id
     * @return
     */
    @DeleteMapping
    @ApiOperation(value = "根据id删除分类")
    public Result deleteById(@RequestParam @NotNull(message = "分类ID不能为空") Integer id){
        log.info("根据id删除分类：{}",id);
        categoryService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改分类
     * @param categoryDTO
     * @return
     */
    @PutMapping
    @ApiOperation(value = "修改分类")
    public Result update(@RequestBody @Valid ProductCategoryDTO categoryDTO){
        log.info("修改分类：{}",categoryDTO);
        categoryService.update(categoryDTO);
        return Result.success();
    }


    /**
     * 启用禁用分类
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation(value = "启用禁用分类")
    public Result startOrStop(@PathVariable @NotNull(message = "状态不能为空") Integer status, @RequestParam @NotNull(message = "分类ID不能为空") Long id){
        log.info("启用禁用分类：{}, {}",status,id);
        categoryService.startOrStop(status,id);
        return Result.success();
    }

    /**
     * 根据类型查询分类
     */
    @GetMapping("/list")
    @ApiOperation(value = "根据类型查询分类")
    public Result<List<ProductCategory>> list(@RequestParam(required = false) Integer type){
        log.info("根据类型查询分类：{}",type);
        List<ProductCategory> list = categoryService.list(type);
        return Result.success(list);
    }


}
