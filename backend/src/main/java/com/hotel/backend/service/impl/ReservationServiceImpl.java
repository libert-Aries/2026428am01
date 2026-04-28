package com.hotel.backend.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.backend.dto.ReservationDTO;
import com.hotel.backend.entity.Reservation;
import com.hotel.backend.entity.Room;
import com.hotel.backend.mapper.ReservationMapper;
import com.hotel.backend.service.ReservationService;
import com.hotel.backend.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

}
