package com.freshgo.controller.admin;

import com.freshgo.dto.ProductDTO;
import com.freshgo.dto.ProductPageQueryDTO;
import com.freshgo.entity.Product;
import com.freshgo.result.PageResult;
import com.freshgo.result.Result;
import com.freshgo.service.ProductService;
import com.freshgo.vo.ProductVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * 菜品管理
 */
@RestController
@RequestMapping({"/admin/product", "/admin/dish"})
@Slf4j
@Api(tags = "菜品相关接口")
@Validated
public class ProductController {

    @Autowired
    private ProductService dishService;

    @Autowired
    private RedisTemplate redisTemplate;
    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping
    @ApiOperation(value = "新增菜品")
    @CacheEvict(cacheNames = "dishCache",key = "#dishDTO.categoryId")
    public Result save(@RequestBody @Valid ProductDTO dishDTO){
        log.info("新增菜品：{}",dishDTO);
        dishService.saveWithFlavor(dishDTO);

        return Result.success();
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @ApiOperation(value = "菜品分页查询")
    public Result<PageResult> page(@Valid ProductPageQueryDTO dishPageQueryDTO){
        log.info("菜品分页查询: {}", dishPageQueryDTO);
        PageResult pageResult =dishService.pageQuery(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 批量删除菜品
     * @param ids
     * @return
     */
    @DeleteMapping
    @ApiOperation(value = "批量删除菜品")
    @CacheEvict(cacheNames = "dishCache",allEntries = true)
    public Result delete(@RequestParam @NotEmpty(message = "菜品ID不能为空") List<Long> ids){
        log.info("删除菜品：{}", ids);
        dishService.deleteBatch(ids);



        return Result.success();
    }

    /**
     * 根据id查询菜品和对应的口味
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "根据id查询菜品和对应的口味")
    public Result<ProductVO> getById(@PathVariable @NotNull(message = "菜品ID不能为空") Long id){
        log.info("根据id查询菜品信息：{}", id);
        ProductVO dishVO = dishService.getByIdWithFlavor(id);
        return Result.success(dishVO);
    }

    /**
     * 修改菜品
     * @param dishDTO
     * @return
     */
    @PutMapping
    @ApiOperation(value = "修改菜品")
    @CacheEvict(cacheNames = "dishCache",allEntries = true)
    public Result update(@RequestBody @Valid ProductDTO dishDTO){
        log.info("编辑菜品：{}",dishDTO);
        dishService.updateWithFlavor(dishDTO);

//        //将所有菜品缓存数据清理掉, 所有以dish_开头的key
//        cleanCache("dish_*");


        return Result.success();
    }

    //根据分类id查询菜品
    @GetMapping("/list")
    @ApiOperation(value = "根据分类id查询菜品")
    public Result<List<Product>> list(@RequestParam(required = false) Long categoryId){
        log.info("根据分类id查询菜品：{}", categoryId);
        List<Product> list = dishService.listByCategoryId(categoryId);
        return Result.success(list);
    }

    /**
     * 菜品起售、停售
     */
    @PostMapping("/status/{status}")
    @ApiOperation(value = "菜品起售、停售")
    @CacheEvict(cacheNames = "dishCache",allEntries = true)
    public Result startOrStop(@PathVariable @NotNull(message = "状态不能为空") Integer status, @RequestParam @NotNull(message = "菜品ID不能为空") Long id){
        log.info("菜品起售,停售：{}", status, id);
        dishService.startOrStop(status, id);

//        //将所有菜品缓存数据清理掉, 所有以dish_开头的key
//        cleanCache("dish_*");

        return Result.success();
    }

    private void cleanCache(String pattern){
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }

}
