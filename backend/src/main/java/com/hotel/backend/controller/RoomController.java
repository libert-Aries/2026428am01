package com.hotel.backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.backend.common.Result;
import com.hotel.backend.dto.RoomDTO;
import com.hotel.backend.entity.Room;
import com.hotel.backend.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping("/page")
    public Result<Page<Room>> getRoomPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false) String status) {
        log.info("获取房间列表，pageNum={}, pageSize={}", pageNum, pageSize);
        Page<Room> page = roomService.getRoomPage(pageNum, pageSize, roomNumber, roomType, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Room> getRoomById(@PathVariable Long id) {
        log.info("根据ID获取房间，id={}", id);
        Room room = roomService.getRoomById(id);
        if (room == null) {
            return Result.error("房间不存在");
        }
        return Result.success(room);
    }

    @PostMapping
    public Result<Boolean> addRoom(@RequestBody @Validated RoomDTO roomDTO) {
        log.info("添加房间，roomDTO={}", roomDTO);
        boolean result = roomService.addRoom(roomDTO);
        if (result) {
            return Result.success("添加成功", true);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> updateRoom(@RequestBody @Validated RoomDTO roomDTO) {
        log.info("更新房间，roomDTO={}", roomDTO);
        if (roomDTO.getId() == null) {
            return Result.error("ID不能为空");
        }
        boolean result = roomService.updateRoom(roomDTO);
        if (result) {
            return Result.success("更新成功", true);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRoom(@PathVariable Long id) {
        log.info("删除房间，id={}", id);
        boolean result = roomService.deleteRoom(id);
        if (result) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    @GetMapping("/available")
    public Result<List<Room>> getAvailableRooms() {
        log.info("获取可用房间列表");
        List<Room> rooms = roomService.getAvailableRooms();
        return Result.success(rooms);
    }

}
