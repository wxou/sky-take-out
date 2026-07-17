package com.freshgo.service;

import com.freshgo.dto.ProductCategoryDTO;
import com.freshgo.dto.ProductCategoryPageQueryDTO;
import com.freshgo.entity.ProductCategory;
import com.freshgo.result.PageResult;

import java.util.List;

public interface ProductCategoryService {
    /**
     * 新增分类
     * @param categoryDTO
     */
    void save(ProductCategoryDTO categoryDTO);

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    PageResult pageQuery(ProductCategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据id删除分类
     * @param id
     */
    void deleteById(Integer id);

    /**
     * 修改分类
     * @param categoryDTO
     */
    void update(ProductCategoryDTO categoryDTO);

    /**
     * 启用禁用分类
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<ProductCategory> list(Integer type);
}
