package com.freshgo.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.freshgo.constant.MessageConstant;
import com.freshgo.constant.StatusConstant;
import com.freshgo.context.BaseContext;
import com.freshgo.dto.ProductCategoryDTO;
import com.freshgo.dto.ProductCategoryPageQueryDTO;
import com.freshgo.entity.ProductCategory;
import com.freshgo.exception.DeletionNotAllowedException;
import com.freshgo.mapper.ProductCategoryMapper;
import com.freshgo.mapper.ProductMapper;
import com.freshgo.mapper.ProductBundleMapper;
import com.freshgo.result.PageResult;
import com.freshgo.service.ProductCategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductCategoryServiceImpl implements ProductCategoryService {

    @Autowired
    private ProductCategoryMapper categoryMapper;

    @Autowired
    private ProductMapper dishMapper;

    @Autowired
    private ProductBundleMapper setmealMapper;

    /**
     * 新增分类
     * @param categoryDTO
     */
    @Override
    public void save(ProductCategoryDTO categoryDTO) {
        ProductCategory category = new ProductCategory();

        //对象属性拷贝
        BeanUtils.copyProperties(categoryDTO, category);

        //设置分类状态，默认正常状态(1表示正常,0表示锁定)
        category.setStatus(StatusConstant.ENABLE);


        categoryMapper.insert(category);

    }

    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(ProductCategoryPageQueryDTO categoryPageQueryDTO) {
        //开始分页查询
        PageHelper.startPage(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize());

        Page<ProductCategory> page = categoryMapper.pageQuery(categoryPageQueryDTO);

        long total = page.getTotal();
        List< ProductCategory> records = page.getResult();

        return new PageResult(total, records);
    }

    /**
     * 根据id删除分类
     * @param id
     */
    @Override
    public void deleteById(Integer id) {
        //查询当前分类是否关联了菜品，如果关联了就抛出业务异常
        Integer count = dishMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }

        //查询当前分类是否关联了套餐，如果关联了就抛出业务异常
        count = setmealMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }

        categoryMapper.deleteById(id);
    }

    /**
     * 修改分类
     * @param categoryDTO
     */
    @Override
    public void update(ProductCategoryDTO categoryDTO) {
        ProductCategory category = new ProductCategory();
        BeanUtils.copyProperties(categoryDTO, category);

        categoryMapper.update(category);

    }

    /**
     * 启用禁用分类
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        ProductCategory category = ProductCategory.builder()
                .status(status)
                .id(id)
                .build();

        categoryMapper.update(category);

    }

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    @Override
    public List<ProductCategory> list(Integer type) {
        return categoryMapper.list(type);
    }
}
