package com.freshgo.controller.admin;

import com.freshgo.dto.ProductBundleDTO;
import com.freshgo.dto.ProductBundlePageQueryDTO;
import com.freshgo.entity.ProductBundle;
import com.freshgo.result.PageResult;
import com.freshgo.result.Result;
import com.freshgo.service.ProductBundleService;
import com.freshgo.vo.ProductBundleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping({"/admin/product-bundle", "/admin/setmeal"})
@Api(tags = "套餐相关接口")
@Slf4j
@Validated
public class ProductBundleController {

    @Autowired
    private ProductBundleService setmealService;
    /**
     * 新增套餐
     * @param setmealDTO
     * @return
     */
    @PostMapping
    @ApiOperation(value = "新增套餐")
    @CacheEvict(cacheNames = "setmealCache",key = "#setmealDTO.categoryId") //key: setmealCache::1
    public Result save(@RequestBody @Valid ProductBundleDTO setmealDTO){
        log.info("新增套餐：{}",setmealDTO);
        setmealService.saveWithDish(setmealDTO);
        return Result.success();
    }

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "套餐分页查询")
    public Result<PageResult> page(@Valid ProductBundlePageQueryDTO setmealPageQueryDTO){
        log.info("分页查询：{}",setmealPageQueryDTO);
        PageResult pageResult = setmealService.pageQuery(setmealPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 套餐起售、停售
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation(value = "套餐起售、停售")
    @CacheEvict(cacheNames = "setmealCache",allEntries = true)
    public Result startOrStop(@PathVariable @NotNull(message = "状态不能为空") Integer status, @RequestParam @NotNull(message = "套餐ID不能为空") Long id){
        log.info("套餐起售、停售：{}",status,id);
        setmealService.startOrStop(status,id);
        return Result.success();
    }

    /**
     * 根据id查询套餐
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "根据id查询套餐")
    public Result<ProductBundleVO> getById(@PathVariable @NotNull(message = "套餐ID不能为空") Long id){
        log.info("根据id查询套餐：{}",id);
        ProductBundleVO  setmealvo = setmealService.getByIdWithDish(id);
        return Result.success(setmealvo);
    }

    /**
     * 修改套餐
     */
    @PutMapping
    @ApiOperation(value = "修改套餐")
    @CacheEvict(cacheNames = "setmealCache",allEntries = true)
    public Result update(@RequestBody @Valid ProductBundleDTO setmealDTO){
        log.info("修改套餐：{}",setmealDTO);
        setmealService.update(setmealDTO);
        return Result.success();
    }


    /**
     * 批量删除套餐
     */
    @DeleteMapping
    @ApiOperation(value = "批量删除套餐")
    @CacheEvict(cacheNames = "setmealCache",allEntries = true)
    public Result delete(@RequestParam @NotEmpty(message = "套餐ID不能为空") List<Long> ids){
        log.info("批量删除套餐：{}",ids);
        setmealService.deleteBatch(ids);
        return Result.success();
    }

}
