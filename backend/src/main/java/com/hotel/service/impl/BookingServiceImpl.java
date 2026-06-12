package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.BookingMapper;
import com.hotel.mapper.RoomTypeMapper;
import com.hotel.service.BookingService;
import com.hotel.service.RoomService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingMapper bookingMapper;
    private final RoomTypeMapper roomTypeMapper;
    private final RoomService roomService;

    public BookingServiceImpl(BookingMapper bookingMapper, RoomTypeMapper roomTypeMapper, RoomService roomService) {
        this.bookingMapper = bookingMapper;
        this.roomTypeMapper = roomTypeMapper;
        this.roomService = roomService;
    }

    private void enrichBooking(Booking booking) {
        if (booking == null) return;
        if (booking.getRoomId() != null) {
            try {
                booking.setRoom(roomService.getRoomById(booking.getRoomId()));
            } catch (Exception ignored) {}
        }
    }

    private void enrichBookings(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) return;
        bookings.forEach(this::enrichBooking);
    }

    @Override
    public Booking getBookingById(Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预订不存在");
        }
        enrichBooking(booking);
        return booking;
    }

    @Override
    public Page<Booking> getBookingPage(PageQuery pageQuery) {
        Page<Booking> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Booking::getCreatedAt);
        Page<Booking> result = bookingMapper.selectPage(page, wrapper);
        enrichBookings(result.getRecords());
        return result;
    }

    @Override
    public List<Booking> getBookingsByRoomId(Long roomId) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Booking::getRoomId, roomId).orderByDesc(Booking::getCreatedAt);
        List<Booking> bookings = bookingMapper.selectList(wrapper);
        enrichBookings(bookings);
        return bookings;
    }

    @Override
    public boolean checkDateConflict(Long roomId, LocalDate checkinDate, LocalDate checkoutDate, Long excludeBookingId) {
        if (checkinDate.isAfter(checkoutDate) || checkinDate.isEqual(checkoutDate)) {
            throw new BusinessException("入住日期必须早于退房日期");
        }

        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Booking::getRoomId, roomId)
               .notIn(Booking::getStatus, "CANCELLED", "CHECKED_OUT")
               .and(w -> w.lt(Booking::getCheckinDate, checkoutDate)
                          .gt(Booking::getCheckoutDate, checkinDate));

        if (excludeBookingId != null) {
            wrapper.ne(Booking::getId, excludeBookingId);
        }

        return bookingMapper.selectCount(wrapper) > 0;
    }

    @Override
    public String generateBookingNo() {
        String prefix = "BK" + LocalDate.now().toString().replace("-", "");
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return prefix + suffix;
    }

    @Override
    public void addBooking(Booking booking) {
        Room room = roomService.getRoomById(booking.getRoomId());
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        if ("MAINTENANCE".equals(room.getStatus())) {
            throw new BusinessException("房间" + room.getRoomNo() + "处于维修状态，无法预订");
        }
        if ("CLEANING".equals(room.getStatus())) {
            throw new BusinessException("房间" + room.getRoomNo() + "处于清洁状态，暂时无法预订");
        }
        
        if (checkDateConflict(booking.getRoomId(), booking.getCheckinDate(), booking.getCheckoutDate(), null)) {
            throw new BusinessException("该房间在所选时间段内已有预订");
        }

        int days = (int) ChronoUnit.DAYS.between(booking.getCheckinDate(), booking.getCheckoutDate());
        booking.setDays(days);

        RoomType roomType = roomTypeMapper.selectById(room.getRoomTypeId());
        if (roomType != null) {
            booking.setTotalAmount(roomType.getPrice().multiply(java.math.BigDecimal.valueOf(days)));
        }

        booking.setBookingNo(generateBookingNo());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());
        if (booking.getStatus() == null) {
            booking.setStatus("PENDING");
        }
        bookingMapper.insert(booking);
    }

    @Override
    public void updateBooking(Booking booking) {
        Booking existBooking = bookingMapper.selectById(booking.getId());
        if (existBooking == null) {
            throw new BusinessException("预订不存在");
        }

        if (booking.getRoomId() != null || booking.getCheckinDate() != null || booking.getCheckoutDate() != null) {
            Long roomId = booking.getRoomId() != null ? booking.getRoomId() : existBooking.getRoomId();
            LocalDate checkinDate = booking.getCheckinDate() != null ? booking.getCheckinDate() : existBooking.getCheckinDate();
            LocalDate checkoutDate = booking.getCheckoutDate() != null ? booking.getCheckoutDate() : existBooking.getCheckoutDate();

            Room room = roomService.getRoomById(roomId);
            if (room == null) {
                throw new BusinessException("房间不存在");
            }
            if ("MAINTENANCE".equals(room.getStatus())) {
                throw new BusinessException("房间" + room.getRoomNo() + "处于维修状态，无法预订");
            }
            if ("CLEANING".equals(room.getStatus())) {
                throw new BusinessException("房间" + room.getRoomNo() + "处于清洁状态，暂时无法预订");
            }

            if (checkDateConflict(roomId, checkinDate, checkoutDate, booking.getId())) {
                throw new BusinessException("该房间在所选时间段内已有预订");
            }

            int days = (int) ChronoUnit.DAYS.between(checkinDate, checkoutDate);
            booking.setDays(days);
        }

        booking.setUpdatedAt(LocalDateTime.now());
        bookingMapper.updateById(booking);
    }

    @Override
    public void deleteBooking(Long id) {
        if (bookingMapper.selectById(id) == null) {
            throw new BusinessException("预订不存在");
        }
        bookingMapper.deleteById(id);
    }

    @Override
    public void cancelBooking(Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预订不存在");
        }
        booking.setStatus("CANCELLED");
        booking.setUpdatedAt(LocalDateTime.now());
        bookingMapper.updateById(booking);
    }

    @Override
    public List<Booking> getBookingsByDateRange(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Booking::getStatus, "CANCELLED")
               .lt(Booking::getCheckinDate, endDate)
               .gt(Booking::getCheckoutDate, startDate)
               .orderByAsc(Booking::getCheckinDate);
        List<Booking> bookings = bookingMapper.selectList(wrapper);
        enrichBookings(bookings);
        return bookings;
    }
}
