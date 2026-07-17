package com.freshgo.mapper;

import com.github.pagehelper.Page;
import com.freshgo.annotation.AutoFill;
import com.freshgo.dto.ProductBundleDTO;
import com.freshgo.dto.ProductBundlePageQueryDTO;
import com.freshgo.entity.ProductBundle;
import com.freshgo.enumeration.OperationType;
import com.freshgo.vo.ProductItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductBundleMapper {
    /**
     * 根据分类id查询分类使用数量
     * @param id
     * @return
     */
    @Select("select count(id) from product_bundle where category_id = #{categoryId}")
    Integer countByCategoryId(Integer id);

    /**
     * 新增套餐
     * @param setmeal
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(ProductBundle setmeal);

    /**
     * 套餐分页查询
     */
    Page<ProductBundle> pageQuery(ProductBundlePageQueryDTO setmealPageQueryDTO);

    /**
     * 修改套餐
     * @param setmeal
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(ProductBundle setmeal);

    /**
     * 根据id查询
     * @param id
     * @return
     */
    @Select("select * from product_bundle where id = #{id}")
    ProductBundle getById(Long id);

    /**
     * 批量删除套餐
     * @param ids
     */
    void deleteByIds(@Param("ids") List<Long> ids);

    /**
     * 动态条件查询套餐
     * @param setmeal
     * @return
     */
    List<ProductBundle> list(ProductBundle setmeal);

    /**
     * 根据套餐id查询菜品选项
     * @param productBundleId
     * @return
     */
    @Select("select sd.name, sd.copies, d.image, d.description " +
            "from product_bundle_item sd left join product d on sd.product_id = d.id " +
            "where sd.product_bundle_id = #{productBundleId}")
    List<ProductItemVO> getDishItemByProductBundleId(Long productBundleId);

    /**
     * 根据条件统计套餐数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
