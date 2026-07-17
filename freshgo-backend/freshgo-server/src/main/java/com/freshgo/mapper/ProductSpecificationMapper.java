package com.freshgo.mapper;

import com.freshgo.annotation.AutoFill;
import com.freshgo.entity.ProductSpecification;
import com.freshgo.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductSpecificationMapper {

    /**
     * 批量插入口味数据
     * @param flavors
     */
//    @AutoFill(value = OperationType.INSERT)
    void insertBatch(List<ProductSpecification> flavors);

    /**
     * 根据菜品id删除对应的口味数据
     * @param dishId
     * @return
     */
    @Delete("delete from product_specification where dish_id = #{dishId}")
    void deleteByDishId(Long dishId);

    /**
     * 根据菜品id批量删除对应的口味数据
     * @param dishIds
     * @return
     */
    void deleteByDishIds(List<Long> dishIds);

    /**
     * 根据菜品id查询对应的口味数据
     * @param dishId
     * @return
     */
    @Select("select * from product_specification where dish_id = #{dishId}")
    List<ProductSpecification> getByDishId(Long dishId);
}
