package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.RoomType;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.RoomTypeMapper;
import com.hotel.service.RoomTypeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomTypeServiceImpl implements RoomTypeService {

    private final RoomTypeMapper roomTypeMapper;

    public RoomTypeServiceImpl(RoomTypeMapper roomTypeMapper) {
        this.roomTypeMapper = roomTypeMapper;
    }

    @Override
    public RoomType getRoomTypeById(Long id) {
        RoomType roomType = roomTypeMapper.selectById(id);
        if (roomType == null) {
            throw new BusinessException("房型不存在");
        }
        return roomType;
    }

    @Override
    public List<RoomType> getAllRoomTypes() {
        LambdaQueryWrapper<RoomType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoomType::getStatus, (byte) 1).orderByAsc(RoomType::getId);
        return roomTypeMapper.selectList(wrapper);
    }

    @Override
    public Page<RoomType> getRoomTypePage(PageQuery pageQuery) {
        Page<RoomType> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<RoomType> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(RoomType::getCreatedAt);
        return roomTypeMapper.selectPage(page, wrapper);
    }

    @Override
    public void addRoomType(RoomType roomType) {
        roomType.setCreatedAt(LocalDateTime.now());
        roomType.setUpdatedAt(LocalDateTime.now());
        if (roomType.getStatus() == null) {
            roomType.setStatus((byte) 1);
        }
        roomTypeMapper.insert(roomType);
    }

    @Override
    public void updateRoomType(RoomType roomType) {
        if (roomTypeMapper.selectById(roomType.getId()) == null) {
            throw new BusinessException("房型不存在");
        }
        roomType.setUpdatedAt(LocalDateTime.now());
        roomTypeMapper.updateById(roomType);
    }

    @Override
    public void deleteRoomType(Long id) {
        if (roomTypeMapper.selectById(id) == null) {
            throw new BusinessException("房型不存在");
        }
        roomTypeMapper.deleteById(id);
    }
}
