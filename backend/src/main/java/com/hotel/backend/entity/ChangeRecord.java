package com.hotel.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("change_record")
public class ChangeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String recordNo;

    private String changeType;

    private Long srcReservationId;

    private Long srcRoomId;

    private String srcCustomerName;

    private String srcCustomerPhone;

    private Long targetReservationId;

    private Long targetRoomId;

    private String targetCustomerName;

    private String targetCustomerPhone;

    private String oldCustomerName;

    private String oldCustomerPhone;

    private String newCustomerName;

    private String newCustomerPhone;

    private BigDecimal oldDeposit;

    private BigDecimal newDeposit;

    private String reason;

    private LocalDateTime createTime;

    private Long operatorId;

    private String operatorName;

    @TableField(exist = false)
    private String srcRoomNumber;

    @TableField(exist = false)
    private String targetRoomNumber;

}
