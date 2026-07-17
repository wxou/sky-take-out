package com.freshgo.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.freshgo.entity.ProductBundleItem;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductBundleDTO implements Serializable {

    private Long id;

    @NotNull(message = "套餐分类不能为空")
    private Long categoryId;

    @NotBlank(message = "套餐名称不能为空")
    private String name;

    @NotNull(message = "套餐价格不能为空")
    @DecimalMin(value = "0.01", message = "套餐价格必须大于0")
    private BigDecimal price;

    private Integer status;

    private String description;

    private String image;

    @JsonAlias("setmealDishes")
    private List<ProductBundleItem> items = new ArrayList<>();

}
