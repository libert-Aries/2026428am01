package com.hotel.backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.backend.dto.RoomDTO;
import com.hotel.backend.entity.Room;

import java.util.List;

public interface RoomService extends IService<Room> {

    Page<Room> getRoomPage(Integer pageNum, Integer pageSize, String roomNumber, String roomType, String status);

    boolean addRoom(RoomDTO roomDTO);

    boolean updateRoom(RoomDTO roomDTO);

    boolean deleteRoom(Long id);

    Room getRoomById(Long id);

    List<Room> getAvailableRooms();

}
