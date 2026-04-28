package com.hotel.backend.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.backend.dto.CustomerInfoUpdateDTO;
import com.hotel.backend.dto.ReservationDTO;
import com.hotel.backend.dto.RoomChangeDTO;
import com.hotel.backend.dto.RoomExchangeDTO;
import com.hotel.backend.entity.Reservation;
import com.hotel.backend.entity.Room;
import com.hotel.backend.mapper.ReservationMapper;
import com.hotel.backend.service.ChangeRecordService;
import com.hotel.backend.service.ReservationService;
import com.hotel.backend.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> 
        implements ReservationService {

    @Autowired
    private RoomService roomService;

    @Autowired
    private ChangeRecordService changeRecordService;

    @Override
    public Page<Reservation> getReservationPage(Integer pageNum, Integer pageSize,
            String customerName, String customerPhone, String status) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(customerName), Reservation::getCustomerName, customerName)
                .eq(StrUtil.isNotBlank(customerPhone), Reservation::getCustomerPhone, customerPhone)
                .eq(StrUtil.isNotBlank(status), Reservation::getStatus, status)
                .orderByDesc(Reservation::getCreateTime);
        
        Page<Reservation> resultPage = this.page(page, queryWrapper);
        
        resultPage.getRecords().forEach(this::fillRoomInfo);
        
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addReservation(ReservationDTO reservationDTO) {
        LocalDate checkInDate = reservationDTO.getCheckInDate();
        LocalDate checkOutDate = reservationDTO.getCheckOutDate();
        
        if (checkInDate.isAfter(checkOutDate)) {
            throw new RuntimeException("入住日期不能晚于退房日期");
        }
        
        if (checkInDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("入住日期不能早于今天");
        }
        
        if (!checkRoomAvailable(reservationDTO.getRoomId(), checkInDate, checkOutDate, null)) {
            throw new RuntimeException("该房间在指定日期范围内已被预约");
        }
        
        Reservation reservation = new Reservation();
        BeanUtils.copyProperties(reservationDTO, reservation);
        reservation.setReservationNo(generateReservationNo());
        reservation.setStatus("已预约");
        reservation.setCreateTime(LocalDateTime.now());
        reservation.setUpdateTime(LocalDateTime.now());
        reservation.setDeleted(0);
        
        return this.save(reservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateReservation(ReservationDTO reservationDTO) {
        Reservation existing = this.getById(reservationDTO.getId());
        if (existing == null) {
            throw new RuntimeException("预约记录不存在");
        }
        
        if (!"已预约".equals(existing.getStatus())) {
            throw new RuntimeException("只有已预约状态的记录可以修改");
        }
        
        LocalDate checkInDate = reservationDTO.getCheckInDate();
        LocalDate checkOutDate = reservationDTO.getCheckOutDate();
        
        if (checkInDate != null && checkOutDate != null) {
            if (checkInDate.isAfter(checkOutDate)) {
                throw new RuntimeException("入住日期不能晚于退房日期");
            }
            
            if (!checkRoomAvailable(reservationDTO.getRoomId(), checkInDate, checkOutDate, 
                    reservationDTO.getId())) {
                throw new RuntimeException("该房间在指定日期范围内已被预约");
            }
        }
        
        Reservation reservation = new Reservation();
        BeanUtils.copyProperties(reservationDTO, reservation);
        reservation.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(reservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteReservation(Long id) {
        return this.removeById(id);
    }

    @Override
    public Reservation getReservationById(Long id) {
        Reservation reservation = this.getById(id);
        if (reservation != null) {
            fillRoomInfo(reservation);
        }
        return reservation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelReservation(Long id, String remark) {
        Reservation reservation = this.getById(id);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        
        if (!"已预约".equals(reservation.getStatus())) {
            throw new RuntimeException("只有已预约状态的记录可以取消");
        }
        
        reservation.setStatus("已取消");
        reservation.setRemark(StrUtil.isNotBlank(remark) ? remark : "客户取消预约");
        reservation.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(reservation);
    }

    @Override
    public List<Reservation> getReservationsByRoomId(Long roomId) {
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getRoomId, roomId)
                .eq(Reservation::getStatus, "已预约")
                .ge(Reservation::getCheckOutDate, LocalDate.now())
                .orderByAsc(Reservation::getCheckInDate);
        
        List<Reservation> reservations = this.list(queryWrapper);
        reservations.forEach(this::fillRoomInfo);
        
        return reservations;
    }

    @Override
    public boolean checkRoomAvailable(Long roomId, LocalDate checkInDate, 
            LocalDate checkOutDate, Long excludeReservationId) {
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getRoomId, roomId)
                .eq(Reservation::getStatus, "已预约")
                .ne(excludeReservationId != null, Reservation::getId, excludeReservationId)
                .and(wrapper -> wrapper
                        .between(Reservation::getCheckInDate, checkInDate, checkOutDate.minusDays(1))
                        .or()
                        .between(Reservation::getCheckOutDate, checkInDate.plusDays(1), checkOutDate)
                        .or()
                        .apply("check_in_date <= {0} AND check_out_date >= {1}", checkInDate, checkOutDate)
                );
        
        return this.count(queryWrapper) == 0;
    }

    private void fillRoomInfo(Reservation reservation) {
        if (reservation.getRoomId() != null) {
            Room room = roomService.getById(reservation.getRoomId());
            if (room != null) {
                reservation.setRoom(room);
                reservation.setRoomNumber(room.getRoomNumber());
                reservation.setRoomType(room.getRoomType());
            }
        }
    }

    private String generateReservationNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = IdUtil.randomUUID().substring(0, 6).toUpperCase();
        return "RES" + dateStr + randomStr;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeRoom(RoomChangeDTO roomChangeDTO) {
        Reservation reservation = this.getById(roomChangeDTO.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        
        if (!"已预约".equals(reservation.getStatus())) {
            throw new RuntimeException("只有已预约状态的记录可以更换房间");
        }
        
        if (reservation.getRoomId().equals(roomChangeDTO.getNewRoomId())) {
            throw new RuntimeException("不能更换到同一房间");
        }
        
        if (!checkRoomAvailable(roomChangeDTO.getNewRoomId(), 
                reservation.getCheckInDate(), reservation.getCheckOutDate(), 
                reservation.getId())) {
            throw new RuntimeException("目标房间在指定日期范围内已被预约");
        }
        
        Long oldRoomId = reservation.getRoomId();
        String customerName = reservation.getCustomerName();
        String customerPhone = reservation.getCustomerPhone();
        
        reservation.setRoomId(roomChangeDTO.getNewRoomId());
        if (roomChangeDTO.getNewDeposit() != null) {
            reservation.setDeposit(roomChangeDTO.getNewDeposit());
        }
        reservation.setUpdateTime(LocalDateTime.now());
        
        boolean result = this.updateById(reservation);
        
        if (result) {
            changeRecordService.logRoomChange(
                    reservation.getId(),
                    oldRoomId,
                    roomChangeDTO.getNewRoomId(),
                    customerName,
                    customerPhone,
                    roomChangeDTO.getReason()
            );
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean exchangeRoom(RoomExchangeDTO roomExchangeDTO) {
        Reservation resA = this.getById(roomExchangeDTO.getReservationIdA());
        Reservation resB = this.getById(roomExchangeDTO.getReservationIdB());
        
        if (resA == null || resB == null) {
            throw new RuntimeException("预约记录不存在");
        }
        
        if (!"已预约".equals(resA.getStatus()) || !"已预约".equals(resB.getStatus())) {
            throw new RuntimeException("只有已预约状态的记录可以交换房间");
        }
        
        if (resA.getId().equals(resB.getId())) {
            throw new RuntimeException("不能与自己交换");
        }
        
        if (resA.getRoomId().equals(resB.getRoomId())) {
            throw new RuntimeException("两个预约的房间相同，无需交换");
        }
        
        Long roomIdA = resA.getRoomId();
        Long roomIdB = resB.getRoomId();
        String nameA = resA.getCustomerName();
        String phoneA = resA.getCustomerPhone();
        String nameB = resB.getCustomerName();
        String phoneB = resB.getCustomerPhone();
        
        boolean dateOverlap = !resA.getCheckOutDate().isBefore(resB.getCheckInDate()) 
                && !resB.getCheckOutDate().isBefore(resA.getCheckInDate());
        
        if (dateOverlap) {
            if (!checkRoomAvailable(roomIdA, resA.getCheckInDate(), resA.getCheckOutDate(), resA.getId())
                    || !checkRoomAvailable(roomIdB, resB.getCheckInDate(), resB.getCheckOutDate(), resB.getId())) {
                throw new RuntimeException("交换后存在日期冲突，无法交换");
            }
        }
        
        resA.setRoomId(roomIdB);
        resA.setUpdateTime(LocalDateTime.now());
        
        resB.setRoomId(roomIdA);
        resB.setUpdateTime(LocalDateTime.now());
        
        boolean resultA = this.updateById(resA);
        boolean resultB = this.updateById(resB);
        
        if (resultA && resultB) {
            changeRecordService.logRoomExchange(
                    resA.getId(), roomIdA, nameA, phoneA,
                    resB.getId(), roomIdB, nameB, phoneB,
                    roomExchangeDTO.getReason()
            );
        }
        
        return resultA && resultB;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCustomerInfo(CustomerInfoUpdateDTO updateDTO) {
        Reservation reservation = this.getById(updateDTO.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        
        if (!"已预约".equals(reservation.getStatus())) {
            throw new RuntimeException("只有已预约状态的记录可以修改信息");
        }
        
        String oldName = reservation.getCustomerName();
        String oldPhone = reservation.getCustomerPhone();
        BigDecimal oldDeposit = reservation.getDeposit();
        
        boolean hasChange = false;
        
        if (StrUtil.isNotBlank(updateDTO.getNewCustomerName()) 
                && !updateDTO.getNewCustomerName().equals(oldName)) {
            reservation.setCustomerName(updateDTO.getNewCustomerName());
            hasChange = true;
        }
        
        if (StrUtil.isNotBlank(updateDTO.getNewCustomerPhone()) 
                && !updateDTO.getNewCustomerPhone().equals(oldPhone)) {
            reservation.setCustomerPhone(updateDTO.getNewCustomerPhone());
            hasChange = true;
        }
        
        if (updateDTO.getNewDeposit() != null 
                && updateDTO.getNewDeposit().compareTo(oldDeposit) != 0) {
            reservation.setDeposit(updateDTO.getNewDeposit());
            hasChange = true;
        }
        
        if (!hasChange) {
            throw new RuntimeException("没有需要修改的信息");
        }
        
        reservation.setUpdateTime(LocalDateTime.now());
        boolean result = this.updateById(reservation);
        
        if (result) {
            String newName = StrUtil.isNotBlank(updateDTO.getNewCustomerName()) 
                    ? updateDTO.getNewCustomerName() : oldName;
            String newPhone = StrUtil.isNotBlank(updateDTO.getNewCustomerPhone()) 
                    ? updateDTO.getNewCustomerPhone() : oldPhone;
            BigDecimal newDeposit = updateDTO.getNewDeposit() != null 
                    ? updateDTO.getNewDeposit() : oldDeposit;
            
            changeRecordService.logCustomerInfoChange(
                    reservation.getId(),
                    oldName, oldPhone, newName, newPhone,
                    oldDeposit, newDeposit,
                    updateDTO.getReason()
            );
        }
        
        return result;
    }

    @Override
    public List<Reservation> getExchangeableReservations(Long reservationId) {
        Reservation current = this.getById(reservationId);
        if (current == null || !"已预约".equals(current.getStatus())) {
            throw new RuntimeException("预约记录不存在或状态无效");
        }
        
        LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Reservation::getStatus, "已预约")
                .ne(Reservation::getId, reservationId)
                .orderByDesc(Reservation::getCreateTime);
        
        List<Reservation> reservations = this.list(queryWrapper);
        reservations.forEach(this::fillRoomInfo);
        
        return reservations;
    }

}
