package com.freshgo.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class OrdersConfirmDTO implements Serializable {

    @NotNull(message = "订单ID不能为空")
    private Long id;

    private Integer status;

}
