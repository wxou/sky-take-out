package com.freshgo.mapper;

import com.github.pagehelper.Page;
import com.freshgo.annotation.AutoFill;
import com.freshgo.dto.ProductPageQueryDTO;
import com.freshgo.entity.Product;
import com.freshgo.enumeration.OperationType;
import com.freshgo.vo.ProductVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductMapper {
    /**
     * 根据分类id查询菜品数量
     * @param id
     * @return
     */
    @Select("select count(id) from product where category_id = #{categoryId}")
    Integer countByCategoryId(Integer id);

    /**
     * 插入菜品数据
     * @param dish
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(Product dish);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    Page<ProductVO> pageQuery(ProductPageQueryDTO dishPageQueryDTO);

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    @Select("select * from product where id = #{id}")
    Product getById(Long id);

    /**
     * 根据id删除菜品数据
     * @param id
     */
    @Delete("delete from product where id = #{id}")
    void deleteById(Long id);

    /**
     * 批量删除菜品数据
     * @param ids
     */
    void deleteByIds(@Param("ids") List<Long> ids);

    /**
     * 修改菜品数据
     * @param dish
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Product dish);

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @Select("select * from product where category_id = #{categoryId}")
    List<Product> listByCategoryId(Long categoryId);

    /**
     * 根据分类id和菜品状态查询菜品
     * @param dish
     * @return
     */
    List<Product> list(Product dish);


    /**
     * 根据条件统计菜品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
