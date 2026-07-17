package com.freshgo.controller.user;

import com.freshgo.entity.ProductCategory;
import com.freshgo.result.Result;
import com.freshgo.service.ProductCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userCategoryController")
@RequestMapping({"/user/product-category", "/user/category"})
@Api(tags = "C端-分类接口")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService categoryService;

    /**
     * 查询分类
     * @param type
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("查询分类")
    public Result<List<ProductCategory>> list(Integer type) {
        List<ProductCategory> list = categoryService.list(type);
        return Result.success(list);
    }
}
