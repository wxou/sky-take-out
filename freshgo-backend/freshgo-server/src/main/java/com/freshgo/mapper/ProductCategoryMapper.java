package com.freshgo.mapper;

import com.github.pagehelper.Page;
import com.freshgo.annotation.AutoFill;
import com.freshgo.dto.ProductCategoryPageQueryDTO;
import com.freshgo.entity.ProductCategory;
import com.freshgo.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ProductCategoryMapper {
    /**
     * 插入分类数据
     * @param category
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into product_category (type, name, sort, create_time, update_time, create_user, update_user, status) " +
    "values (#{type},#{name},#{sort},#{createTime},#{updateTime},#{createUser},#{updateUser},#{status})")
    void insert(ProductCategory category);

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    Page<ProductCategory> pageQuery(ProductCategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据id删除分类数据
     * @param id
     */
    @Delete("delete from product_category where id = #{id}")
    void deleteById(Integer id);

    /**
     * 修改分类数据
     * @param category
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(ProductCategory category);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<ProductCategory> list(Integer type);
}
