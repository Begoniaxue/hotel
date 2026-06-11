package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.CleaningTask;
import com.hotel.entity.Room;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.RoomMapper;
import com.hotel.service.CleaningTaskService;
import com.hotel.service.RoomService;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomMapper roomMapper;
    private final CleaningTaskService cleaningTaskService;

    public RoomServiceImpl(RoomMapper roomMapper, @Lazy CleaningTaskService cleaningTaskService) {
        this.roomMapper = roomMapper;
        this.cleaningTaskService = cleaningTaskService;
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

        String oldStatus = existRoom.getStatus();
        String newStatus = room.getStatus();

        room.setUpdatedAt(LocalDateTime.now());
        roomMapper.updateById(room);

        if (newStatus != null && "CLEANING".equals(newStatus) && !"CLEANING".equals(oldStatus)) {
            createCleaningTask(room);
        }
    }

    @Override
    public void updateRoomStatus(Long id, String status) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        String oldStatus = room.getStatus();
        room.setStatus(status);
        room.setUpdatedAt(LocalDateTime.now());
        roomMapper.updateById(room);

        if ("CLEANING".equals(status) && !"CLEANING".equals(oldStatus)) {
            createCleaningTask(room);
        }
    }

    private void createCleaningTask(Room room) {
        if (hasPendingCleaningTask(room.getId())) {
            return;
        }
        CleaningTask task = new CleaningTask();
        task.setRoomId(room.getId());
        task.setTaskType("DAILY");
        task.setStatus("PENDING");
        task.setPriority("NORMAL");
        task.setRemark("房间状态变更为打扫，自动创建保洁任务");
        cleaningTaskService.addCleaningTask(task);
    }

    private boolean hasPendingCleaningTask(Long roomId) {
        try {
            List<CleaningTask> tasks = cleaningTaskService.getTasksByRoomId(roomId);
            return tasks != null && tasks.stream()
                    .anyMatch(t -> "PENDING".equals(t.getStatus()) || "IN_PROGRESS".equals(t.getStatus()));
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void deleteRoom(Long id) {
        if (roomMapper.selectById(id) == null) {
            throw new BusinessException("房间不存在");
        }
        roomMapper.deleteById(id);
    }
}
