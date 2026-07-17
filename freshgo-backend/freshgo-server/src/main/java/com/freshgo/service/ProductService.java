package com.freshgo.service;

import com.freshgo.dto.ProductDTO;
import com.freshgo.dto.ProductPageQueryDTO;
import com.freshgo.entity.Product;
import com.freshgo.result.PageResult;
import com.freshgo.vo.ProductVO;

import java.util.List;

public interface ProductService {

    /**
     * 新增菜品和对应的口味
     * @param dishDTO
     */
    public void saveWithFlavor(ProductDTO dishDTO);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    PageResult pageQuery(ProductPageQueryDTO dishPageQueryDTO);


    /**
     * 批量删除菜品
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据id查询菜品和对应的口味数据
     * @param id
     * @return
     */
    ProductVO getByIdWithFlavor(Long id);

    /**
     * 根据id修改菜品基本信息和对应的口味数据
     * @param dishDTO
     */
    void updateWithFlavor(ProductDTO dishDTO);

    /**
     *根据分类id查询菜品
     * @param categoryId
     * @return
     */
    List<Product> listByCategoryId(Long categoryId);

    /**
     * 启用、禁用菜品
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 动态查询菜品和口味
     * @param  categoryId
     * @return
     */
    List<ProductVO> listWithFlavor(Long categoryId);
}
