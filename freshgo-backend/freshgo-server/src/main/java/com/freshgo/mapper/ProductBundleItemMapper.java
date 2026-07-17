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
     * @param productIds
     * @return
     */
    List<Long> getProductBundleIdsByProductIds(List<Long> productIds);

    /**
     * 根据套餐id查询菜品id
     * @param productBundleIds
     * @return
     */
    List<Long> getProductIdsByProductBundleIds(List<Long> productBundleIds);

    /**
     * 批量插入套餐菜品关系数据
     * @param items
     */
//    @AutoFill(value = OperationType.INSERT)
    void insertBatch(List<ProductBundleItem> items);

    /**
     * 根据套餐id查询套餐菜品关系
     * @param setmealID
     * @return
     */
    List<ProductBundleItem> getByProductBundleId(Long setmealID);

    /**
     * 根据套餐id删除套餐中菜品数据
     * @param productBundleId
     * @return
     */
    @Delete("delete from product_bundle_item where product_bundle_id = #{productBundleId}")
    void deleteByProductBundleId(Long productBundleId);

    /**
     * 根据套餐id批量删除套餐中的菜品数据
     * @param productBundleIds
     */
    void deleteByProductBundleIds(List<Long> productBundleIds);
}
