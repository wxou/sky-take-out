package com.freshgo.service;

import com.freshgo.dto.ProductBundleDTO;
import com.freshgo.dto.ProductBundlePageQueryDTO;
import com.freshgo.entity.ProductBundle;
import com.freshgo.result.PageResult;
import com.freshgo.vo.ProductItemVO;
import com.freshgo.vo.ProductBundleVO;

import java.util.List;

public interface ProductBundleService {
    /**
     * 新增套餐
     * @param setmealDTO
     */
    void saveWithDish(ProductBundleDTO setmealDTO);

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    PageResult pageQuery(ProductBundlePageQueryDTO setmealPageQueryDTO);

    /**
     * 套餐起售、停售
     * @param status
     * @param id
     * @return
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据id查询套餐和套餐菜品关系
     * @param id
     * @return
     */
    ProductBundleVO getByIdWithDish(Long id);

    /**
     * 根据ID修改套餐和套餐中的菜品数据
     * @param setmealDTO
     */
    void update(ProductBundleDTO setmealDTO);

    /**
     * 批量删除套餐
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 条件查询
     * @param categoryId
     * @return
     */
    List<ProductBundle> list(Long categoryId);

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    List<ProductItemVO> getDishItemById(Long id);
}
