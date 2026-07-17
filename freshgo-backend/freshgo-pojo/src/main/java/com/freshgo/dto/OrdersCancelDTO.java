package com.freshgo.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class OrdersCancelDTO implements Serializable {

    @NotNull(message = "订单ID不能为空")
    private Long id;

    @NotBlank(message = "取消原因不能为空")
    private String cancelReason;

}
