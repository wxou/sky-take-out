package com.freshgo.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import java.io.Serializable;

@Data
public class ShoppingCartDTO implements Serializable {

    @JsonAlias("dishId")
    private Long productId;
    @JsonAlias("setmealId")
    private Long productBundleId;
    @JsonAlias("dishFlavor")
    private String productSpecification;

    @AssertTrue(message = "菜品ID和套餐ID至少需要提供一个")
    public boolean isDishOrSetmealPresent() {
        return productId != null || productBundleId != null;
    }

}
