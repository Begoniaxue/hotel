package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.Result;
import com.hotel.dto.BatchCancelDTO;
import com.hotel.dto.BatchNotifyDTO;
import com.hotel.dto.BatchRescheduleDTO;
import com.hotel.dto.BatchTagDTO;
import com.hotel.dto.OrderQueryDTO;
import com.hotel.entity.Booking;
import com.hotel.service.BookingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final BookingService bookingService;

    public OrderController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/page")
    public Result<Page<Booking>> searchOrders(OrderQueryDTO query) {
        return Result.success(bookingService.searchOrders(query));
    }

    @GetMapping("/{id}")
    public Result<Booking> getOrderById(@PathVariable Long id) {
        return Result.success(bookingService.getBookingById(id));
    }

    @PostMapping("/batch/cancel")
    public Result<Void> batchCancel(@RequestBody BatchCancelDTO dto) {
        bookingService.batchCancel(dto);
        return Result.success();
    }

    @PostMapping("/batch/reschedule")
    public Result<Void> batchReschedule(@RequestBody BatchRescheduleDTO dto) {
        bookingService.batchReschedule(dto);
        return Result.success();
    }

    @PostMapping("/batch/tags")
    public Result<Void> batchSetTags(@RequestBody BatchTagDTO dto) {
        bookingService.batchSetTags(dto);
        return Result.success();
    }

    @PostMapping("/batch/notify")
    public Result<Void> batchSendNotification(@RequestBody BatchNotifyDTO dto) {
        bookingService.batchSendNotification(dto);
        return Result.success();
    }

    @PutMapping("/{id}/tag")
    public Result<Void> setTag(
            @PathVariable Long id,
            @RequestParam String tag,
            @RequestParam(required = false, defaultValue = "false") Boolean remove) {
        bookingService.setTag(id, tag, remove);
        return Result.success();
    }
}
