package com.hotel.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CustomerInfoUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "预约ID不能为空")
    private Long reservationId;

    private String newCustomerName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String newCustomerPhone;

    private BigDecimal newDeposit;

    @NotBlank(message = "更改原因不能为空")
    private String reason;

}
