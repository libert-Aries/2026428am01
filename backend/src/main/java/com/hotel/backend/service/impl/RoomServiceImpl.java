package com.hotel.backend.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.backend.dto.RoomDTO;
import com.hotel.backend.entity.Room;
import com.hotel.backend.mapper.RoomMapper;
import com.hotel.backend.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    @Override
    public Page<Room> getRoomPage(Integer pageNum, Integer pageSize, String roomNumber, String roomType, String status) {
        Page<Room> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Room> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(roomNumber), Room::getRoomNumber, roomNumber)
                .eq(StrUtil.isNotBlank(roomType), Room::getRoomType, roomType)
                .eq(StrUtil.isNotBlank(status), Room::getStatus, status)
                .orderByDesc(Room::getCreateTime);
        return this.page(page, queryWrapper);
    }

    @Override
    public boolean addRoom(RoomDTO roomDTO) {
        Room room = new Room();
        BeanUtils.copyProperties(roomDTO, room);
        room.setCreateTime(LocalDateTime.now());
        room.setUpdateTime(LocalDateTime.now());
        room.setDeleted(0);
        if (StrUtil.isBlank(room.getStatus())) {
            room.setStatus("空闲");
        }
        return this.save(room);
    }

    @Override
    public boolean updateRoom(RoomDTO roomDTO) {
        Room room = new Room();
        BeanUtils.copyProperties(roomDTO, room);
        room.setUpdateTime(LocalDateTime.now());
        return this.updateById(room);
    }

    @Override
    public boolean deleteRoom(Long id) {
        return this.removeById(id);
    }

    @Override
    public Room getRoomById(Long id) {
        return this.getById(id);
    }

    @Override
    public List<Room> getAvailableRooms() {
        LambdaQueryWrapper<Room> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Room::getStatus, "空闲");
        return this.list(queryWrapper);
    }

}
