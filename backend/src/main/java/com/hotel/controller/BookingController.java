package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.entity.Booking;
import com.hotel.service.BookingService;
import com.hotel.util.SecurityUtil;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/{id}")
    public Result<Booking> getBookingById(@PathVariable Long id) {
        return Result.success(bookingService.getBookingById(id));
    }

    @GetMapping("/page")
    public Result<Page<Booking>> getBookingPage(PageQuery pageQuery) {
        return Result.success(bookingService.getBookingPage(pageQuery));
    }

    @GetMapping("/room/{roomId}")
    public Result<List<Booking>> getBookingsByRoomId(@PathVariable Long roomId) {
        return Result.success(bookingService.getBookingsByRoomId(roomId));
    }

    @GetMapping("/check-conflict")
    public Result<Boolean> checkDateConflict(
            @RequestParam Long roomId,
            @RequestParam LocalDate checkinDate,
            @RequestParam LocalDate checkoutDate,
            @RequestParam(required = false) Long excludeBookingId) {
        boolean conflict = bookingService.checkDateConflict(roomId, checkinDate, checkoutDate, excludeBookingId);
        return Result.success(conflict);
    }

    @PostMapping
    public Result<Void> addBooking(@RequestBody Booking booking) {
        booking.setCreatedBy(SecurityUtil.getCurrentUserId());
        bookingService.addBooking(booking);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateBooking(@RequestBody Booking booking) {
        bookingService.updateBooking(booking);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return Result.success();
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return Result.success();
    }

    @GetMapping("/date-range")
    public Result<List<Booking>> getBookingsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return Result.success(bookingService.getBookingsByDateRange(startDate, endDate));
    }
}
