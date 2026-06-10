package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.entity.CleaningTask;
import com.hotel.service.CleaningTaskService;
import com.hotel.util.SecurityUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cleaning-tasks")
public class CleaningTaskController {

    private final CleaningTaskService cleaningTaskService;

    public CleaningTaskController(CleaningTaskService cleaningTaskService) {
        this.cleaningTaskService = cleaningTaskService;
    }

    @GetMapping("/{id}")
    public Result<CleaningTask> getCleaningTaskById(@PathVariable Long id) {
        return Result.success(cleaningTaskService.getCleaningTaskById(id));
    }

    @GetMapping("/page")
    public Result<Page<CleaningTask>> getCleaningTaskPage(PageQuery pageQuery) {
        return Result.success(cleaningTaskService.getCleaningTaskPage(pageQuery));
    }

    @GetMapping("/cleaner/{cleanerId}")
    public Result<List<CleaningTask>> getTasksByCleanerId(@PathVariable Long cleanerId) {
        return Result.success(cleaningTaskService.getTasksByCleanerId(cleanerId));
    }

    @PostMapping
    public Result<Void> addCleaningTask(@RequestBody CleaningTask cleaningTask) {
        cleaningTask.setCreatedBy(SecurityUtil.getCurrentUserId());
        cleaningTaskService.addCleaningTask(cleaningTask);
        return Result.success();
    }

    @PutMapping("/{id}/assign")
    public Result<Void> assignTask(@PathVariable Long id, @RequestParam Long cleanerId) {
        cleaningTaskService.assignTask(id, cleanerId);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateTaskStatus(@PathVariable Long id, @RequestParam String status) {
        cleaningTaskService.updateTaskStatus(id, status);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateCleaningTask(@RequestBody CleaningTask cleaningTask) {
        cleaningTaskService.updateCleaningTask(cleaningTask);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCleaningTask(@PathVariable Long id) {
        cleaningTaskService.deleteCleaningTask(id);
        return Result.success();
    }
}
