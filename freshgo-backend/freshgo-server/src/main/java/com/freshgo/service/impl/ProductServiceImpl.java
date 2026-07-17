package com.freshgo.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.freshgo.constant.MessageConstant;
import com.freshgo.constant.StatusConstant;
import com.freshgo.dto.ProductDTO;
import com.freshgo.dto.ProductPageQueryDTO;
import com.freshgo.entity.Product;
import com.freshgo.entity.ProductSpecification;
import com.freshgo.exception.DeletionNotAllowedException;
import com.freshgo.mapper.ProductSpecificationMapper;
import com.freshgo.mapper.ProductMapper;
import com.freshgo.mapper.ProductBundleItemMapper;
import com.freshgo.result.PageResult;
import com.freshgo.service.ProductService;
import com.freshgo.vo.ProductVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper dishMapper;

    @Autowired
    private ProductSpecificationMapper productSpecificationMapper;

    @Autowired
    private ProductBundleItemMapper setmealDishMapper;
    /**
     * 新增菜品和对应的口味
     * @param dishDTO
     */
    @Transactional
    @Override
    public void saveWithFlavor(ProductDTO dishDTO) {

        Product dish = new Product();

        BeanUtils.copyProperties(dishDTO,dish);
        applyFreshProductDefaults(dish);

        //向菜品表插入1条数据
        dishMapper.insert(dish);

        //获取插入后的菜品的id
        Long productId = dish.getId();

        //向口味表插入n条数据
        List<ProductSpecification> specifications = dishDTO.getSpecifications();
        if (specifications != null && specifications.size() > 0){
            specifications.forEach(productSpecification -> productSpecification.setProductId(productId));
            productSpecificationMapper.insertBatch(specifications);

        }

    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(ProductPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<ProductVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 批量删除菜品
     * @param ids
     */
    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {

        //判断菜品是否能够删除 -- 是否存在起售中的菜品
        for (Long id : ids) {
            Product dish = dishMapper.getById(id);
            if (dish.getStatus() == StatusConstant.ENABLE){
                //菜品处于起售中，不能删除
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //判断菜品是否能够删除 -- 是否被套餐关联了
        List<Long> productBundleIds = setmealDishMapper.getProductBundleIdsByProductIds(ids);
        if (productBundleIds != null && productBundleIds.size() > 0){
            //当前菜品被套餐关联了,不能删除
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //删除菜品表中的数据
        dishMapper.deleteByIds(ids);
        //删除口味表关联的数据
        productSpecificationMapper.deleteByProductIds(ids);
//        for (Long id : ids) {
//            dishMapper.deleteById(id);
//            //删除菜品口味的关联数据
//            productSpecificationMapper.deleteByProductId(id);
//        }

        //List<Long> canDeleteIds = new ArrayList<>(ids);

        // 判断菜品是否能够删除 -- 过滤掉起售中的菜品
//        List<Long> enableProductIds = new ArrayList<>();
//        for (Long id : ids) {
//            Product dish = dishMapper.getById(id);
//            if (dish != null && dish.getStatus() == StatusConstant.ENABLE) {
//                enableProductIds.add(id);
//            }
//        }
//        if (!enableProductIds.isEmpty()) {
//            canDeleteIds.removeAll(enableProductIds);
//            log.warn("以下菜品处于起售状态，无法删除: {}", enableProductIds);
//        }
//
//        // 判断菜品是否能够删除 -- 过滤掉被套餐关联的菜品
//        if (!canDeleteIds.isEmpty()) {
//            //
//            List<Long> relatedProductBundleIds = setmealDishMapper.getProductBundleIdsByProductIds(canDeleteIds);
//            if (relatedProductBundleIds != null && !relatedProductBundleIds.isEmpty()) {
//                // 获取被关联的菜品id列表
//                List<Long> relatedProductIds = setmealDishMapper.getProductIdsByProductBundleIds(relatedProductBundleIds);
//                if (relatedProductIds != null && !relatedProductIds.isEmpty()) {
//                    canDeleteIds.removeAll(relatedProductIds);
//                    log.warn("以下菜品被套餐关联，无法删除: {}", relatedProductIds);
//                }
//            }
//
//            // 删除可以删除的菜品
//            if (!canDeleteIds.isEmpty()) {
//                // 批量删除菜品表中的数据
//                dishMapper.deleteByIds(canDeleteIds);
//                // 批量删除菜品口味的关联数据
//                productSpecificationMapper.deleteByProductIds(canDeleteIds);
//                log.info("成功删除菜品: {}", canDeleteIds);
//            }
//        }
//
//        // 如果所有菜品都不能删除，给出提示
//        if (canDeleteIds.isEmpty() && !ids.isEmpty()) {
//            if (!enableProductIds.isEmpty()) {
//                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
//            } else {
//                throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
//            }
//        }


    }

    /**
     * 根据id查询菜品和对应的口味数据
     * @param id
     * @return
     */
    @Override
    public ProductVO getByIdWithFlavor(Long id) {
        // 查询菜品数据
        Product dish = dishMapper.getById(id);

        // 查询口味数据
        List<ProductSpecification> productSpecifications =productSpecificationMapper.getByProductId(id);
        // 封装DishVO
        ProductVO dishVO = new ProductVO();
        //属性拷贝
        BeanUtils.copyProperties(dish,dishVO);
        dishVO.setSpecifications(productSpecifications);
        return dishVO;
    }

    /**
     * 根据id修改菜品基本信息和对应的口味数据
     * @param dishDTO
     */
    @Override
    @Transactional
    public void updateWithFlavor(ProductDTO dishDTO) {
        //修改菜品表基本信息
        Product dish = new Product();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.update(dish);

        //删除原有口味数据
        productSpecificationMapper.deleteByProductId(dishDTO.getId());

        //插入新的口味数据
        List<ProductSpecification> specifications = dishDTO.getSpecifications();
        if (specifications != null && specifications.size() > 0){
            specifications.forEach(productSpecification -> productSpecification.setProductId(dishDTO.getId()));
            productSpecificationMapper.insertBatch(specifications);
        }



    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @Override
    public List<Product> listByCategoryId(Long categoryId) {
        List<Product> list = dishMapper.listByCategoryId(categoryId);
        return list;
    }

    /**
     * 启用、禁用分类
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Product dish = Product.builder()
                .status(status)
                .id(id)
                .build();
        dishMapper.update(dish);
    }

    /**
     * 条件查询菜品和口味
     * @param categoryId
     * @return
     */
    public List<ProductVO> listWithFlavor(Long categoryId) {

        Product dish = new Product();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);//查询起售中的菜品
        // 查询菜品数据
        List<Product> dishList = dishMapper.list(dish);

        List<ProductVO> dishVOList = new ArrayList<>();

        // 菜品数据进行分装
        for (Product d : dishList) {
            ProductVO dishVO = new ProductVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<ProductSpecification> specifications = productSpecificationMapper.getByProductId(d.getId());

            dishVO.setSpecifications(specifications);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    private void applyFreshProductDefaults(Product dish) {
        if (!StringUtils.hasText(dish.getSkuCode())) {
            dish.setSkuCode("FG-" + UUID.randomUUID().toString()
                    .replace("-", "")
                    .substring(0, 12)
                    .toUpperCase(Locale.ROOT));
        }
        if (!StringUtils.hasText(dish.getUnit())) {
            dish.setUnit("份");
        }
        if (dish.getStock() == null) {
            dish.setStock(0);
        }
    }
}
