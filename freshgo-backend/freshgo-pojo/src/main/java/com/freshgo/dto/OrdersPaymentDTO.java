package com.freshgo.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class OrdersPaymentDTO implements Serializable {

    @NotBlank(message = "订单号不能为空")
    private String orderNumber;

    @NotNull(message = "付款方式不能为空")
    private Integer payMethod;

}
