package com.hotel.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RoomDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "房间号不能为空")
    private String roomNumber;

    @NotBlank(message = "房间类型不能为空")
    private String roomType;

    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    @NotNull(message = "楼层不能为空")
    private Integer floor;

    private String status;

    private String description;

}
