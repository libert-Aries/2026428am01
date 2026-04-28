package com.hotel.backend.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.backend.entity.ChangeRecord;
import com.hotel.backend.entity.Room;
import com.hotel.backend.mapper.ChangeRecordMapper;
import com.hotel.backend.service.ChangeRecordService;
import com.hotel.backend.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class ChangeRecordServiceImpl extends ServiceImpl<ChangeRecordMapper, ChangeRecord> 
        implements ChangeRecordService {

    @Autowired
    private RoomService roomService;

    @Override
    public Page<ChangeRecord> getRecordPage(Integer pageNum, Integer pageSize,
            String changeType, String customerName) {
        Page<ChangeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ChangeRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StrUtil.isNotBlank(changeType), ChangeRecord::getChangeType, changeType)
                .and(StrUtil.isNotBlank(customerName), wrapper -> wrapper
                        .like(ChangeRecord::getSrcCustomerName, customerName)
                        .or()
                        .like(ChangeRecord::getTargetCustomerName, customerName)
                        .or()
                        .like(ChangeRecord::getOldCustomerName, customerName)
                        .or()
                        .like(ChangeRecord::getNewCustomerName, customerName)
                )
                .orderByDesc(ChangeRecord::getCreateTime);
        
        Page<ChangeRecord> resultPage = this.page(page, queryWrapper);
        
        resultPage.getRecords().forEach(this::fillRoomInfo);
        
        return resultPage;
    }

    @Override
    public void logRoomChange(Long reservationId, Long oldRoomId, Long newRoomId,
            String customerName, String customerPhone, String reason) {
        ChangeRecord record = new ChangeRecord();
        record.setRecordNo(generateRecordNo("CHG"));
        record.setChangeType("更换房间");
        record.setSrcReservationId(reservationId);
        record.setSrcRoomId(oldRoomId);
        record.setSrcCustomerName(customerName);
        record.setSrcCustomerPhone(customerPhone);
        record.setTargetRoomId(newRoomId);
        record.setReason(reason);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);
        log.info("记录更换房间操作: reservationId={}, oldRoomId={}, newRoomId={}", 
                reservationId, oldRoomId, newRoomId);
    }

    @Override
    public void logRoomExchange(Long reservationIdA, Long roomIdA, String customerNameA, String customerPhoneA,
            Long reservationIdB, Long roomIdB, String customerNameB, String customerPhoneB,
            String reason) {
        ChangeRecord record = new ChangeRecord();
        record.setRecordNo(generateRecordNo("EXC"));
        record.setChangeType("交换房间");
        record.setSrcReservationId(reservationIdA);
        record.setSrcRoomId(roomIdA);
        record.setSrcCustomerName(customerNameA);
        record.setSrcCustomerPhone(customerPhoneA);
        record.setTargetReservationId(reservationIdB);
        record.setTargetRoomId(roomIdB);
        record.setTargetCustomerName(customerNameB);
        record.setTargetCustomerPhone(customerPhoneB);
        record.setReason(reason);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);
        log.info("记录交换房间操作: reservationIdA={}, reservationIdB={}", 
                reservationIdA, reservationIdB);
    }

    @Override
    public void logCustomerInfoChange(Long reservationId,
            String oldName, String oldPhone, String newName, String newPhone,
            BigDecimal oldDeposit, BigDecimal newDeposit,
            String reason) {
        ChangeRecord record = new ChangeRecord();
        record.setRecordNo(generateRecordNo("MOD"));
        record.setChangeType("修改信息");
        record.setSrcReservationId(reservationId);
        record.setOldCustomerName(oldName);
        record.setOldCustomerPhone(oldPhone);
        record.setNewCustomerName(newName);
        record.setNewCustomerPhone(newPhone);
        record.setOldDeposit(oldDeposit);
        record.setNewDeposit(newDeposit);
        record.setReason(reason);
        record.setCreateTime(LocalDateTime.now());
        this.save(record);
        log.info("记录修改信息操作: reservationId={}", reservationId);
    }

    private void fillRoomInfo(ChangeRecord record) {
        if (record.getSrcRoomId() != null) {
            Room room = roomService.getById(record.getSrcRoomId());
            if (room != null) {
                record.setSrcRoomNumber(room.getRoomNumber());
            }
        }
        if (record.getTargetRoomId() != null) {
            Room room = roomService.getById(record.getTargetRoomId());
            if (room != null) {
                record.setTargetRoomNumber(room.getRoomNumber());
            }
        }
    }

    private String generateRecordNo(String prefix) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = IdUtil.randomUUID().substring(0, 4).toUpperCase();
        return prefix + dateStr + randomStr;
    }

}
