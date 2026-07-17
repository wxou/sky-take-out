package com.freshgo.vo;

import com.freshgo.entity.ProductSpecification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVO implements Serializable {

    private Long id;
    //商品名称
    private String name;
    //商品分类id
    private Long categoryId;
    //商品价格
    private BigDecimal price;
    //商品 SKU 编码
    private String skuCode;
    //品牌
    private String brand;
    //售卖单位
    private String unit;
    //净含量
    private String netContent;
    //产地
    private String origin;
    //储存条件
    private String storageCondition;
    //保质期（天）
    private Integer shelfLifeDays;
    //展示库存；本阶段不参与下单扣减
    private Integer stock;
    //图片
    private String image;
    //描述信息
    private String description;
    //0 停售 1 起售
    private Integer status;
    //更新时间
    private LocalDateTime updateTime;
    //分类名称
    private String categoryName;
    //商品关联的规格选项（兼容原口味结构）
    private List<ProductSpecification> specifications = new ArrayList<>();

    //private Integer copies;
}
