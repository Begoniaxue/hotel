package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Booking;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    Booking getBookingById(Long id);
    Page<Booking> getBookingPage(PageQuery pageQuery);
    List<Booking> getBookingsByRoomId(Long roomId);
    boolean checkDateConflict(Long roomId, LocalDate checkinDate, LocalDate checkoutDate, Long excludeBookingId);
    String generateBookingNo();
    void addBooking(Booking booking);
    void updateBooking(Booking booking);
    void deleteBooking(Long id);
    void cancelBooking(Long id);

    List<Booking> getBookingsByDateRange(LocalDate startDate, LocalDate endDate);
}
