package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.entity.RoomType;
import com.hotel.service.RoomTypeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/room-types")
public class RoomTypeController {

    private final RoomTypeService roomTypeService;

    public RoomTypeController(RoomTypeService roomTypeService) {
        this.roomTypeService = roomTypeService;
    }

    @GetMapping("/{id}")
    public Result<RoomType> getRoomTypeById(@PathVariable Long id) {
        return Result.success(roomTypeService.getRoomTypeById(id));
    }

    @GetMapping("/list")
    public Result<List<RoomType>> getAllRoomTypes() {
        return Result.success(roomTypeService.getAllRoomTypes());
    }

    @GetMapping("/page")
    public Result<Page<RoomType>> getRoomTypePage(PageQuery pageQuery) {
        return Result.success(roomTypeService.getRoomTypePage(pageQuery));
    }

    @PostMapping
    public Result<Void> addRoomType(@RequestBody RoomType roomType) {
        roomTypeService.addRoomType(roomType);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateRoomType(@RequestBody RoomType roomType) {
        roomTypeService.updateRoomType(roomType);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRoomType(@PathVariable Long id) {
        roomTypeService.deleteRoomType(id);
        return Result.success();
    }
}
