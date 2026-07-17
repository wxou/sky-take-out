package com.freshgo.mapper;

import com.freshgo.annotation.AutoFill;
import com.freshgo.entity.ProductBundleItem;
import com.freshgo.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ProductBundleItemMapper {

    /**
     * 根据菜品id查询套餐id
     * @param dishIds
     * @return
     */
    List<Long> getSetmealIdsByDishIds(List<Long> dishIds);

    /**
     * 根据套餐id查询菜品id
     * @param setmealIds
     * @return
     */
    List<Long> getDishIdsBySetmealIds(List<Long> setmealIds);

    /**
     * 批量插入套餐菜品关系数据
     * @param setmealDishes
     */
//    @AutoFill(value = OperationType.INSERT)
    void insertBatch(List<ProductBundleItem> setmealDishes);

    /**
     * 根据套餐id查询套餐菜品关系
     * @param setmealID
     * @return
     */
    List<ProductBundleItem> getBySetmealId(Long setmealID);

    /**
     * 根据套餐id删除套餐中菜品数据
     * @param setmealId
     * @return
     */
    @Delete("delete from product_bundle_item where setmeal_id = #{setmealId}")
    void deleteBySetmealId(Long setmealId);

    /**
     * 根据套餐id批量删除套餐中的菜品数据
     * @param setmealIds
     */
    void deleteBySetmealIds(List<Long> setmealIds);
}
