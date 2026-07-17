package com.freshgo.controller.user;

import com.freshgo.constant.StatusConstant;
import com.freshgo.entity.Product;
import com.freshgo.result.Result;
import com.freshgo.service.ProductService;
import com.freshgo.vo.ProductVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userDishController")
@RequestMapping({"/user/product", "/user/dish"})
@Slf4j
@Api(tags = "C端-菜品浏览接口")
public class ProductController {
    @Autowired
    private ProductService dishService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询菜品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    @Cacheable(cacheNames = "dishCache", key = "#categoryId")
    public Result<List<ProductVO>> list(Long categoryId) {

        List<ProductVO> list = dishService.listWithFlavor(categoryId);

        return Result.success(list);
    }

}
