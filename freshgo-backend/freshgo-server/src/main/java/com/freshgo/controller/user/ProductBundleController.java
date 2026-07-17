package com.freshgo.controller.user;

import com.freshgo.constant.StatusConstant;
import com.freshgo.entity.ProductBundle;
import com.freshgo.result.Result;
import com.freshgo.service.ProductBundleService;
import com.freshgo.vo.ProductItemVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController("userSetmealController")
@RequestMapping({"/user/product-bundle", "/user/setmeal"})
@Api(tags = "C端-套餐浏览接口")
@Validated
public class ProductBundleController {
    @Autowired
    private ProductBundleService setmealService;

    /**
     * 条件查询
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询套餐")
    @Cacheable(cacheNames = "setmealCache",key = "#categoryId") //key: setmealCache::1
    public Result<List<ProductBundle>> list(Long categoryId) {
        List<ProductBundle> list = setmealService.list(categoryId);
        return Result.success(list);
    }

    /**
     * 根据套餐id查询包含的菜品列表
     *
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    @ApiOperation("根据套餐id查询包含的菜品列表")
    public Result<List<ProductItemVO>> dishList(@PathVariable("id") @NotNull(message = "套餐ID不能为空") Long id) {
        List<ProductItemVO> list = setmealService.getDishItemById(id);
        return Result.success(list);
    }
}
