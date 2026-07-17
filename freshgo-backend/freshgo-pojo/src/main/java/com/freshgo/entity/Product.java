package com.freshgo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生鲜商品。
 *
 * <p>为兼容既有接口暂时保留 Product 命名，新增字段用于表达 FreshGo 商品属性。</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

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

    //售卖单位，例如份、盒、袋
    private String unit;

    //净含量，例如500g、12枚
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

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;

}
