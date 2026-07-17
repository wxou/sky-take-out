package com.freshgo.dto;

import lombok.Data;

import javax.validation.constraints.AssertTrue;
import java.io.Serializable;

@Data
public class ShoppingCartDTO implements Serializable {

    private Long dishId;
    private Long setmealId;
    private String dishFlavor;

    @AssertTrue(message = "菜品ID和套餐ID至少需要提供一个")
    public boolean isDishOrSetmealPresent() {
        return dishId != null || setmealId != null;
    }

}
