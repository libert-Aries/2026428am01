package com.hotel.backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.backend.dto.CustomerInfoUpdateDTO;
import com.hotel.backend.dto.ReservationDTO;
import com.hotel.backend.dto.RoomChangeDTO;
import com.hotel.backend.dto.RoomExchangeDTO;
import com.hotel.backend.entity.Reservation;

import java.util.List;

public interface ReservationService extends IService<Reservation> {

    Page<Reservation> getReservationPage(Integer pageNum, Integer pageSize, 
            String customerName, String customerPhone, String status);

    boolean addReservation(ReservationDTO reservationDTO);

    boolean updateReservation(ReservationDTO reservationDTO);

    boolean deleteReservation(Long id);

    Reservation getReservationById(Long id);

    boolean cancelReservation(Long id, String remark);

    List<Reservation> getReservationsByRoomId(Long roomId);

    boolean checkRoomAvailable(Long roomId, java.time.LocalDate checkInDate, 
            java.time.LocalDate checkOutDate, Long excludeReservationId);

    boolean changeRoom(RoomChangeDTO roomChangeDTO);

    boolean exchangeRoom(RoomExchangeDTO roomExchangeDTO);

    boolean updateCustomerInfo(CustomerInfoUpdateDTO updateDTO);

    List<Reservation> getExchangeableReservations(Long reservationId);

}
