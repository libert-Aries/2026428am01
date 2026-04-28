package com.hotel.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class RoomExchangeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "预约A的ID不能为空")
    private Long reservationIdA;

    @NotNull(message = "预约B的ID不能为空")
    private Long reservationIdB;

    @NotBlank(message = "交换原因不能为空")
    private String reason;

}
