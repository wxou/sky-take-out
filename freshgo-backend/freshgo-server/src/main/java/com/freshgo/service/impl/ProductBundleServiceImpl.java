package com.freshgo.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.freshgo.constant.MessageConstant;
import com.freshgo.constant.StatusConstant;
import com.freshgo.dto.ProductBundleDTO;
import com.freshgo.dto.ProductBundlePageQueryDTO;
import com.freshgo.entity.ProductBundle;
import com.freshgo.entity.ProductBundleItem;
import com.freshgo.exception.DeletionNotAllowedException;
import com.freshgo.mapper.ProductBundleItemMapper;
import com.freshgo.mapper.ProductBundleMapper;
import com.freshgo.result.PageResult;
import com.freshgo.service.ProductBundleService;
import com.freshgo.vo.ProductItemVO;
import com.freshgo.vo.ProductBundleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class ProductBundleServiceImpl implements ProductBundleService {

    @Autowired
    private ProductBundleMapper setmealMapper;

    @Autowired
    private ProductBundleItemMapper setmealDishMapper;

    /**
     * 新增套餐，同时需要保存套餐和菜品的关联关系
     * @param setmealDTO
     */
    @Transactional
    @Override
    public void saveWithDish(ProductBundleDTO setmealDTO) {
        //保存套餐数据，操作setmeal，执行insert操作
        //拷贝属性
        ProductBundle setmeal = new ProductBundle();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        setmealMapper.insert(setmeal);

        //保存套餐和菜品的关联关系，操作setmeal_dish，执行insert操作
        Long setmealId = setmeal.getId();
        List<ProductBundleItem> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish -> setmealDish.setSetmealId(setmealId));
        log.info("套餐和菜品的关联关系：{}",setmealDishes);
        setmealDishMapper.insertBatch(setmealDishes);

    }

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(ProductBundlePageQueryDTO setmealPageQueryDTO) {
        //开启分页查询
        PageHelper.startPage(setmealPageQueryDTO.getPage(),setmealPageQueryDTO.getPageSize());

        Page<ProductBundle> page = setmealMapper.pageQuery(setmealPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 套餐起售、停售
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {

        ProductBundle setmeal = ProductBundle.builder()
                .id(id)
                .status(status)
                .build();

        setmealMapper.update(setmeal);
    }

    @Override
    public ProductBundleVO getByIdWithDish(Long id) {
        //先查询套餐数据
        ProductBundle setmeal = setmealMapper.getById(id);

        //在查询套餐和菜品的关联关系
        List<ProductBundleItem> setmealDishes = setmealDishMapper.getBySetmealId(id);

        //组装VO数据
        ProductBundleVO setmealVO = new ProductBundleVO();
        BeanUtils.copyProperties(setmeal, setmealVO);
        //更新时间
        setmealVO.setUpdateTime(setmeal.getUpdateTime());
        setmealVO.setSetmealDishes(setmealDishes);
        log.info("返回的数据: {}",setmealVO);
        return setmealVO;
    }

    /**
     * 根据ID修改套餐和套餐中的菜品数据
     * @param setmealDTO
     */
    @Override
    public void update(ProductBundleDTO setmealDTO) {
        //修改套餐基本数据数据
        ProductBundle setmeal = new ProductBundle();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        setmealMapper.update(setmeal);

        //删除套餐中的菜品数据
        setmealDishMapper.deleteBySetmealId(setmealDTO.getId());

        //插入新的菜品数据
        List<ProductBundleItem> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish -> setmealDish.setSetmealId(setmealDTO.getId()));
        setmealDishMapper.insertBatch(setmealDishes);
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        //判断套餐是否能够删除 -- 是否存在起售中的套餐
        for (Long id : ids) {
            ProductBundle setmeal = setmealMapper.getById(id);
            if (setmeal.getStatus() == StatusConstant.ENABLE) {
                //起售中的套餐不能删除
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
            }
        }
//        //判断套餐是否能够删除 -- 是否存在关联的菜品
//        List<Long> dishIds = setmealDishMapper.getDishIdsBySetmealIds(ids);
//        if (dishIds != null && dishIds.size() > 0) {
//            //关联了菜品，不能删除
//            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
//        }

        //删除套餐中的基本数据
        setmealMapper.deleteByIds(ids);

        //删除套餐中的菜品数据
        setmealDishMapper.deleteBySetmealIds(ids);
    }

    /**
     * 条件查询
     * @param categoryId
     * @return
     */
    public List<ProductBundle> list(Long categoryId) {
        ProductBundle setmeal = new ProductBundle();
        setmeal.setCategoryId(categoryId);
        setmeal.setStatus(StatusConstant.ENABLE);
        List<ProductBundle> list = setmealMapper.list(setmeal);
        return list;
    }

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    public List<ProductItemVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }
}
