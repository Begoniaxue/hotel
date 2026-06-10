package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Room;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.RoomMapper;
import com.hotel.service.RoomService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomMapper roomMapper;

    public RoomServiceImpl(RoomMapper roomMapper) {
        this.roomMapper = roomMapper;
    }

    @Override
    public Room getRoomById(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        return room;
    }

    @Override
    public List<Room> getAllRooms() {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Room::getFloor).orderByAsc(Room::getRoomNo);
        return roomMapper.selectList(wrapper);
    }

    @Override
    public Page<Room> getRoomPage(PageQuery pageQuery) {
        Page<Room> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Room::getFloor).orderByAsc(Room::getRoomNo);
        return roomMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Room> getRoomsByStatus(String status) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getStatus, status).orderByAsc(Room::getFloor).orderByAsc(Room::getRoomNo);
        return roomMapper.selectList(wrapper);
    }

    @Override
    public void addRoom(Room room) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getRoomNo, room.getRoomNo());
        if (roomMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("房间号已存在");
        }

        room.setCreatedAt(LocalDateTime.now());
        room.setUpdatedAt(LocalDateTime.now());
        if (room.getStatus() == null) {
            room.setStatus("AVAILABLE");
        }
        roomMapper.insert(room);
    }

    @Override
    public void updateRoom(Room room) {
        Room existRoom = roomMapper.selectById(room.getId());
        if (existRoom == null) {
            throw new BusinessException("房间不存在");
        }

        if (StringUtils.hasText(room.getRoomNo()) && !room.getRoomNo().equals(existRoom.getRoomNo())) {
            LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Room::getRoomNo, room.getRoomNo());
            if (roomMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("房间号已存在");
            }
        }

        room.setUpdatedAt(LocalDateTime.now());
        roomMapper.updateById(room);
    }

    @Override
    public void updateRoomStatus(Long id, String status) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        room.setStatus(status);
        room.setUpdatedAt(LocalDateTime.now());
        roomMapper.updateById(room);
    }

    @Override
    public void deleteRoom(Long id) {
        if (roomMapper.selectById(id) == null) {
            throw new BusinessException("房间不存在");
        }
        roomMapper.deleteById(id);
    }
}
