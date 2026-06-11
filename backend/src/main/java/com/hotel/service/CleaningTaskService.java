package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.CleaningTask;

import java.util.List;

public interface CleaningTaskService {
    CleaningTask getCleaningTaskById(Long id);
    Page<CleaningTask> getCleaningTaskPage(PageQuery pageQuery);
    List<CleaningTask> getTasksByCleanerId(Long cleanerId);
    List<CleaningTask> getTasksByRoomId(Long roomId);
    String generateTaskNo();
    void addCleaningTask(CleaningTask cleaningTask);
    void assignTask(Long taskId, Long cleanerId);
    void updateTaskStatus(Long taskId, String status);
    void updateCleaningTask(CleaningTask cleaningTask);
    void deleteCleaningTask(Long id);
}
