package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.dto.BatchCancelDTO;
import com.hotel.dto.BatchNotifyDTO;
import com.hotel.dto.BatchRescheduleDTO;
import com.hotel.dto.BatchTagDTO;
import com.hotel.dto.OrderQueryDTO;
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
    Page<Booking> searchOrders(OrderQueryDTO query);
    void batchCancel(BatchCancelDTO dto);
    void batchReschedule(BatchRescheduleDTO dto);
    void batchSetTags(BatchTagDTO dto);
    void batchSendNotification(BatchNotifyDTO dto);
    void setTag(Long id, String tag, Boolean remove);
}
