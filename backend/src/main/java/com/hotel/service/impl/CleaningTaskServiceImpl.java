package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.CleaningTask;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.CleaningTaskMapper;
import com.hotel.service.CleaningTaskService;
import com.hotel.service.RoomService;
import com.hotel.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CleaningTaskServiceImpl implements CleaningTaskService {

    private final CleaningTaskMapper cleaningTaskMapper;
    private final RoomService roomService;
    private final UserService userService;

    public CleaningTaskServiceImpl(CleaningTaskMapper cleaningTaskMapper, RoomService roomService, UserService userService) {
        this.cleaningTaskMapper = cleaningTaskMapper;
        this.roomService = roomService;
        this.userService = userService;
    }

    private void enrichTask(CleaningTask task) {
        if (task == null) return;
        if (task.getRoomId() != null) {
            try {
                task.setRoom(roomService.getRoomById(task.getRoomId()));
            } catch (Exception ignored) {}
        }
        if (task.getCleanerId() != null) {
            try {
                task.setCleaner(userService.getUserById(task.getCleanerId()));
            } catch (Exception ignored) {}
        }
    }

    private void enrichTasks(List<CleaningTask> tasks) {
        if (tasks == null || tasks.isEmpty()) return;
        tasks.forEach(this::enrichTask);
    }

    @Override
    public CleaningTask getCleaningTaskById(Long id) {
        CleaningTask task = cleaningTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("保洁任务不存在");
        }
        enrichTask(task);
        return task;
    }

    @Override
    public Page<CleaningTask> getCleaningTaskPage(PageQuery pageQuery) {
        Page<CleaningTask> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(CleaningTask::getCreatedAt);
        Page<CleaningTask> result = cleaningTaskMapper.selectPage(page, wrapper);
        enrichTasks(result.getRecords());
        return result;
    }

    @Override
    public List<CleaningTask> getTasksByCleanerId(Long cleanerId) {
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CleaningTask::getCleanerId, cleanerId).orderByDesc(CleaningTask::getCreatedAt);
        List<CleaningTask> tasks = cleaningTaskMapper.selectList(wrapper);
        enrichTasks(tasks);
        return tasks;
    }

    @Override
    public List<CleaningTask> getTasksByRoomId(Long roomId) {
        LambdaQueryWrapper<CleaningTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CleaningTask::getRoomId, roomId).orderByDesc(CleaningTask::getCreatedAt);
        List<CleaningTask> tasks = cleaningTaskMapper.selectList(wrapper);
        enrichTasks(tasks);
        return tasks;
    }

    @Override
    public String generateTaskNo() {
        String prefix = "CT" + LocalDate.now().toString().replace("-", "");
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return prefix + suffix;
    }

    @Override
    public void addCleaningTask(CleaningTask cleaningTask) {
        if (cleaningTask.getTaskNo() == null) {
            cleaningTask.setTaskNo(generateTaskNo());
        }
        cleaningTask.setCreatedAt(LocalDateTime.now());
        cleaningTask.setUpdatedAt(LocalDateTime.now());
        if (cleaningTask.getStatus() == null) {
            cleaningTask.setStatus("PENDING");
        }
        if (cleaningTask.getPriority() == null) {
            cleaningTask.setPriority("NORMAL");
        }
        cleaningTaskMapper.insert(cleaningTask);
    }

    @Override
    public void assignTask(Long taskId, Long cleanerId) {
        CleaningTask task = cleaningTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("保洁任务不存在");
        }
        if (!"PENDING".equals(task.getStatus())) {
            throw new BusinessException("只有待处理的任务可以派发");
        }
        task.setCleanerId(cleanerId);
        task.setAssignedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        cleaningTaskMapper.updateById(task);
    }

    @Override
    public void updateTaskStatus(Long taskId, String status) {
        CleaningTask task = cleaningTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("保洁任务不存在");
        }

        if ("IN_PROGRESS".equals(status) && "PENDING".equals(task.getStatus())) {
            task.setStartedAt(LocalDateTime.now());
        }

        if ("COMPLETED".equals(status) && "IN_PROGRESS".equals(task.getStatus())) {
            task.setCompletedAt(LocalDateTime.now());

            if (task.getRoomId() != null) {
                Room room = roomService.getRoomById(task.getRoomId());
                if (room != null && "CLEANING".equals(room.getStatus())) {
                    roomService.updateRoomStatus(task.getRoomId(), "AVAILABLE");
                }
            }
        }

        task.setStatus(status);
        task.setUpdatedAt(LocalDateTime.now());
        cleaningTaskMapper.updateById(task);
    }

    @Override
    public void updateCleaningTask(CleaningTask cleaningTask) {
        if (cleaningTaskMapper.selectById(cleaningTask.getId()) == null) {
            throw new BusinessException("保洁任务不存在");
        }
        cleaningTask.setUpdatedAt(LocalDateTime.now());
        cleaningTaskMapper.updateById(cleaningTask);
    }

    @Override
    public void deleteCleaningTask(Long id) {
        if (cleaningTaskMapper.selectById(id) == null) {
            throw new BusinessException("保洁任务不存在");
        }
        cleaningTaskMapper.deleteById(id);
    }
}
