package com.hotel.backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.backend.entity.ChangeRecord;

public interface ChangeRecordService extends IService<ChangeRecord> {

    Page<ChangeRecord> getRecordPage(Integer pageNum, Integer pageSize, 
            String changeType, String customerName);

    void logRoomChange(Long reservationId, Long oldRoomId, Long newRoomId,
            String customerName, String customerPhone, String reason);

    void logRoomExchange(Long reservationIdA, Long roomIdA, String customerNameA, String customerPhoneA,
            Long reservationIdB, Long roomIdB, String customerNameB, String customerPhoneB,
            String reason);

    void logCustomerInfoChange(Long reservationId, 
            String oldName, String oldPhone, String newName, String newPhone,
            java.math.BigDecimal oldDeposit, java.math.BigDecimal newDeposit,
            String reason);

}
