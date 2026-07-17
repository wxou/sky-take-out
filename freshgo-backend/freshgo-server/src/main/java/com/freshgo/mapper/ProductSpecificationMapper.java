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
     * @param specifications
     */
//    @AutoFill(value = OperationType.INSERT)
    void insertBatch(List<ProductSpecification> specifications);

    /**
     * 根据菜品id删除对应的口味数据
     * @param productId
     * @return
     */
    @Delete("delete from product_specification where product_id = #{productId}")
    void deleteByProductId(Long productId);

    /**
     * 根据菜品id批量删除对应的口味数据
     * @param productIds
     * @return
     */
    void deleteByProductIds(List<Long> productIds);

    /**
     * 根据菜品id查询对应的口味数据
     * @param productId
     * @return
     */
    @Select("select * from product_specification where product_id = #{productId}")
    List<ProductSpecification> getByProductId(Long productId);
}
