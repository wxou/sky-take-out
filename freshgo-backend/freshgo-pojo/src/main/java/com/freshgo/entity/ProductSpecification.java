package com.freshgo.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 菜品口味
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSpecification implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    //商品id
    @JsonAlias("dishId")
    private Long productId;

    //口味名称
    private String name;

    //口味数据list
    private String value;

}
