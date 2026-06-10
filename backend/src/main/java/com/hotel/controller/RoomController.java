package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.entity.Room;
import com.hotel.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/{id}")
    public Result<Room> getRoomById(@PathVariable Long id) {
        return Result.success(roomService.getRoomById(id));
    }

    @GetMapping("/list")
    public Result<List<Room>> getAllRooms() {
        return Result.success(roomService.getAllRooms());
    }

    @GetMapping("/page")
    public Result<Page<Room>> getRoomPage(PageQuery pageQuery) {
        return Result.success(roomService.getRoomPage(pageQuery));
    }

    @GetMapping("/status/{status}")
    public Result<List<Room>> getRoomsByStatus(@PathVariable String status) {
        return Result.success(roomService.getRoomsByStatus(status));
    }

    @PostMapping
    public Result<Void> addRoom(@RequestBody Room room) {
        roomService.addRoom(room);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateRoom(@RequestBody Room room) {
        roomService.updateRoom(room);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateRoomStatus(@PathVariable Long id, @RequestParam String status) {
        roomService.updateRoomStatus(id, status);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return Result.success();
    }
}
