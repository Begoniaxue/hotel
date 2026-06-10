package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Booking;
import com.hotel.entity.Checkin;
import com.hotel.entity.Room;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.CheckinMapper;
import com.hotel.service.BookingService;
import com.hotel.service.CheckinService;
import com.hotel.service.RoomService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class CheckinServiceImpl implements CheckinService {

    private final CheckinMapper checkinMapper;
    private final BookingService bookingService;
    private final RoomService roomService;

    public CheckinServiceImpl(CheckinMapper checkinMapper, BookingService bookingService, RoomService roomService) {
        this.checkinMapper = checkinMapper;
        this.bookingService = bookingService;
        this.roomService = roomService;
    }

    @Override
    public Checkin getCheckinById(Long id) {
        Checkin checkin = checkinMapper.selectById(id);
        if (checkin == null) {
            throw new BusinessException("入住记录不存在");
        }
        return checkin;
    }

    @Override
    public Page<Checkin> getCheckinPage(PageQuery pageQuery) {
        Page<Checkin> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Checkin> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Checkin::getCreatedAt);
        return checkinMapper.selectPage(page, wrapper);
    }

    @Override
    public void checkin(Checkin checkin) {
        if (checkin.getBookingId() != null) {
            Booking booking = bookingService.getBookingById(checkin.getBookingId());
            if ("CANCELLED".equals(booking.getStatus())) {
                throw new BusinessException("预订已取消，无法入住");
            }
            if ("CHECKED_OUT".equals(booking.getStatus())) {
                throw new BusinessException("预订已退房，无法入住");
            }
            if (checkin.getRoomId() == null) {
                checkin.setRoomId(booking.getRoomId());
            }
            if (checkin.getGuestName() == null) {
                checkin.setGuestName(booking.getGuestName());
            }
            if (checkin.getGuestPhone() == null) {
                checkin.setGuestPhone(booking.getGuestPhone());
            }
            if (checkin.getGuestIdCard() == null) {
                checkin.setGuestIdCard(booking.getGuestIdCard());
            }
            if (checkin.getExpectedCheckout() == null) {
                checkin.setExpectedCheckout(booking.getCheckoutDate());
            }
            if (checkin.getDeposit() == null) {
                checkin.setDeposit(booking.getDeposit());
            }

            booking.setStatus("CHECKED_IN");
            bookingService.updateBooking(booking);
        }

        if (checkin.getActualCheckin() == null) {
            checkin.setActualCheckin(LocalDateTime.now());
        }

        Room room = roomService.getRoomById(checkin.getRoomId());
        if (!"AVAILABLE".equals(room.getStatus()) && !"CLEANING".equals(room.getStatus())) {
            throw new BusinessException("房间状态不可用，无法入住");
        }

        roomService.updateRoomStatus(checkin.getRoomId(), "OCCUPIED");

        checkin.setCreatedAt(LocalDateTime.now());
        checkin.setUpdatedAt(LocalDateTime.now());
        checkinMapper.insert(checkin);
    }

    @Override
    public void extendStay(Long checkinId, LocalDate newExpectedCheckout) {
        Checkin checkin = checkinMapper.selectById(checkinId);
        if (checkin == null) {
            throw new BusinessException("入住记录不存在");
        }

        if (newExpectedCheckout.isBefore(checkin.getExpectedCheckout()) || 
            newExpectedCheckout.isEqual(checkin.getExpectedCheckout())) {
            throw new BusinessException("续住日期必须晚于原退房日期");
        }

        if (checkin.getBookingId() != null) {
            Booking booking = bookingService.getBookingById(checkin.getBookingId());
            LocalDate checkinDate = checkin.getActualCheckin().toLocalDate();
            
            if (bookingService.checkDateConflict(checkin.getRoomId(), checkinDate, newExpectedCheckout, checkin.getBookingId())) {
                throw new BusinessException("该房间在续住时间段内已有预订");
            }

            int days = (int) ChronoUnit.DAYS.between(booking.getCheckinDate(), newExpectedCheckout);
            booking.setCheckoutDate(newExpectedCheckout);
            booking.setDays(days);
            bookingService.updateBooking(booking);
        }

        checkin.setExpectedCheckout(newExpectedCheckout);
        checkin.setUpdatedAt(LocalDateTime.now());
        checkinMapper.updateById(checkin);
    }
}
