package com.freshgo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrdersSubmitDTO implements Serializable {

    @NotBlank(message = "下单请求标识不能为空")
    @Size(max = 64, message = "下单请求标识长度不能超过64个字符")
    private String requestId;

    @NotNull(message = "地址簿ID不能为空")
    private Long addressBookId;

    private int payMethod;

    private String remark;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedDeliveryTime;

    private Integer deliveryStatus;

    private Integer tablewareNumber;

    private Integer tablewareStatus;

    private Integer packAmount;

    @NotNull(message = "订单总金额不能为空")
    private BigDecimal amount;
}
