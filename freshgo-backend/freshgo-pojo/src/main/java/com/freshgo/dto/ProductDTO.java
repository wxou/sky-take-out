package com.freshgo.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.freshgo.entity.ProductSpecification;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductDTO implements Serializable {

    private Long id;

    @NotBlank(message = "商品名称不能为空")
    private String name;

    @NotNull(message = "商品分类不能为空")
    private Long categoryId;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    private BigDecimal price;

    @Size(max = 64, message = "SKU编码不能超过64个字符")
    private String skuCode;

    @Size(max = 64, message = "品牌不能超过64个字符")
    private String brand;

    @Size(max = 16, message = "售卖单位不能超过16个字符")
    private String unit;

    @Size(max = 32, message = "净含量不能超过32个字符")
    private String netContent;

    @Size(max = 128, message = "产地不能超过128个字符")
    private String origin;

    @Size(max = 128, message = "储存条件不能超过128个字符")
    private String storageCondition;

    @Min(value = 0, message = "保质期不能小于0")
    private Integer shelfLifeDays;

    @Min(value = 0, message = "库存不能小于0")
    private Integer stock;

    @NotBlank(message = "菜品图片不能为空")
    private String image;

    private String description;

    private Integer status;

    @JsonAlias("flavors")
    private List<ProductSpecification> specifications = new ArrayList<>();

}
