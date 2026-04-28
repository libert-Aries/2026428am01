package com.hotel.backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.backend.common.Result;
import com.hotel.backend.dto.CustomerInfoUpdateDTO;
import com.hotel.backend.dto.ReservationDTO;
import com.hotel.backend.dto.RoomChangeDTO;
import com.hotel.backend.dto.RoomExchangeDTO;
import com.hotel.backend.entity.Reservation;
import com.hotel.backend.service.ReservationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping("/page")
    public Result<Page<Reservation>> getReservationPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String customerPhone,
            @RequestParam(required = false) String status) {
        log.info("获取预约列表，pageNum={}, pageSize={}", pageNum, pageSize);
        Page<Reservation> page = reservationService.getReservationPage(pageNum, pageSize, 
                customerName, customerPhone, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Reservation> getReservationById(@PathVariable Long id) {
        log.info("根据ID获取预约，id={}", id);
        Reservation reservation = reservationService.getReservationById(id);
        if (reservation == null) {
            return Result.error("预约记录不存在");
        }
        return Result.success(reservation);
    }

    @PostMapping
    public Result<Boolean> addReservation(@RequestBody @Validated ReservationDTO reservationDTO) {
        log.info("添加预约，reservationDTO={}", reservationDTO);
        try {
            boolean result = reservationService.addReservation(reservationDTO);
            if (result) {
                return Result.success("预约成功", true);
            }
            return Result.error("预约失败");
        } catch (RuntimeException e) {
            log.error("预约失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Boolean> updateReservation(@RequestBody @Validated ReservationDTO reservationDTO) {
        log.info("更新预约，reservationDTO={}", reservationDTO);
        if (reservationDTO.getId() == null) {
            return Result.error("ID不能为空");
        }
        try {
            boolean result = reservationService.updateReservation(reservationDTO);
            if (result) {
                return Result.success("更新成功", true);
            }
            return Result.error("更新失败");
        } catch (RuntimeException e) {
            log.error("更新预约失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteReservation(@PathVariable Long id) {
        log.info("删除预约，id={}", id);
        boolean result = reservationService.deleteReservation(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancelReservation(@PathVariable Long id, 
            @RequestParam(required = false) String remark) {
        log.info("取消预约，id={}, remark={}", id, remark);
        try {
            boolean result = reservationService.cancelReservation(id, remark);
            if (result) {
                return Result.success("取消成功", true);
            }
            return Result.error("取消失败");
        } catch (RuntimeException e) {
            log.error("取消预约失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/room/{roomId}")
    public Result<List<Reservation>> getReservationsByRoomId(@PathVariable Long roomId) {
        log.info("获取房间的预约记录，roomId={}", roomId);
        List<Reservation> reservations = reservationService.getReservationsByRoomId(roomId);
        return Result.success(reservations);
    }

    @GetMapping("/check-available")
    public Result<Boolean> checkRoomAvailable(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkInDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOutDate,
            @RequestParam(required = false) Long excludeReservationId) {
        log.info("检查房间是否可用，roomId={}, checkInDate={}, checkOutDate={}", 
                roomId, checkInDate, checkOutDate);
        boolean available = reservationService.checkRoomAvailable(roomId, checkInDate, 
                checkOutDate, excludeReservationId);
        return Result.success(available);
    }

    @PostMapping("/change-room")
    public Result<Boolean> changeRoom(@RequestBody @Validated RoomChangeDTO roomChangeDTO) {
        log.info("更换房间，roomChangeDTO={}", roomChangeDTO);
        try {
            boolean result = reservationService.changeRoom(roomChangeDTO);
            if (result) {
                return Result.success("更换成功", true);
            }
            return Result.error("更换失败");
        } catch (RuntimeException e) {
            log.error("更换房间失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/exchange-room")
    public Result<Boolean> exchangeRoom(@RequestBody @Validated RoomExchangeDTO roomExchangeDTO) {
        log.info("交换房间，roomExchangeDTO={}", roomExchangeDTO);
        try {
            boolean result = reservationService.exchangeRoom(roomExchangeDTO);
            if (result) {
                return Result.success("交换成功", true);
            }
            return Result.error("交换失败");
        } catch (RuntimeException e) {
            log.error("交换房间失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/update-customer-info")
    public Result<Boolean> updateCustomerInfo(@RequestBody @Validated CustomerInfoUpdateDTO updateDTO) {
        log.info("修改入住人员信息，updateDTO={}", updateDTO);
        try {
            boolean result = reservationService.updateCustomerInfo(updateDTO);
            if (result) {
                return Result.success("修改成功", true);
            }
            return Result.error("修改失败");
        } catch (RuntimeException e) {
            log.error("修改入住人员信息失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/exchangeable/{reservationId}")
    public Result<List<Reservation>> getExchangeableReservations(@PathVariable Long reservationId) {
        log.info("获取可交换的预约列表，reservationId={}", reservationId);
        try {
            List<Reservation> reservations = reservationService.getExchangeableReservations(reservationId);
            return Result.success(reservations);
        } catch (RuntimeException e) {
            log.error("获取可交换预约列表失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

}
