package com.hotel.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RoomChangeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "预约ID不能为空")
    private Long reservationId;

    @NotNull(message = "目标房间ID不能为空")
    private Long newRoomId;

    private BigDecimal newDeposit;

    @NotBlank(message = "更换原因不能为空")
    private String reason;

}
