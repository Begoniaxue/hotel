package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Room;

import java.util.List;

public interface RoomService {
    Room getRoomById(Long id);
    List<Room> getAllRooms();
    Page<Room> getRoomPage(PageQuery pageQuery);
    List<Room> getRoomsByStatus(String status);
    void addRoom(Room room);
    void updateRoom(Room room);
    void updateRoomStatus(Long id, String status);
    void deleteRoom(Long id);
}
