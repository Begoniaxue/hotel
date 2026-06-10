package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.RoomType;

import java.util.List;

public interface RoomTypeService {
    RoomType getRoomTypeById(Long id);
    List<RoomType> getAllRoomTypes();
    Page<RoomType> getRoomTypePage(PageQuery pageQuery);
    void addRoomType(RoomType roomType);
    void updateRoomType(RoomType roomType);
    void deleteRoomType(Long id);
}
