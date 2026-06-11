package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.*;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.CheckoutMapper;
import com.hotel.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class CheckoutServiceImpl implements CheckoutService {

    private final CheckoutMapper checkoutMapper;
    private final CheckinService checkinService;
    private final BookingService bookingService;
    private final RoomService roomService;
    private final RoomTypeService roomTypeService;
    private final CleaningTaskService cleaningTaskService;

    public CheckoutServiceImpl(CheckoutMapper checkoutMapper, CheckinService checkinService, BookingService bookingService,
                              RoomService roomService, RoomTypeService roomTypeService, CleaningTaskService cleaningTaskService) {
        this.checkoutMapper = checkoutMapper;
        this.checkinService = checkinService;
        this.bookingService = bookingService;
        this.roomService = roomService;
        this.roomTypeService = roomTypeService;
        this.cleaningTaskService = cleaningTaskService;
    }

    private void enrichCheckout(Checkout checkout) {
        if (checkout == null) return;
        if (checkout.getRoomId() != null) {
            try {
                checkout.setRoom(roomService.getRoomById(checkout.getRoomId()));
            } catch (Exception ignored) {}
        }
        if (checkout.getBookingId() != null) {
            try {
                checkout.setBooking(bookingService.getBookingById(checkout.getBookingId()));
            } catch (Exception ignored) {}
        }
        if (checkout.getCheckinId() != null) {
            try {
                checkout.setCheckin(checkinService.getCheckinById(checkout.getCheckinId()));
            } catch (Exception ignored) {}
        }
    }

    private void enrichCheckouts(List<Checkout> checkouts) {
        if (checkouts == null || checkouts.isEmpty()) return;
        checkouts.forEach(this::enrichCheckout);
    }

    @Override
    public Checkout getCheckoutById(Long id) {
        Checkout checkout = checkoutMapper.selectById(id);
        if (checkout == null) {
            throw new BusinessException("退房记录不存在");
        }
        enrichCheckout(checkout);
        return checkout;
    }

    @Override
    public Page<Checkout> getCheckoutPage(PageQuery pageQuery) {
        Page<Checkout> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        LambdaQueryWrapper<Checkout> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Checkout::getCreatedAt);
        Page<Checkout> result = checkoutMapper.selectPage(page, wrapper);
        enrichCheckouts(result.getRecords());
        return result;
    }

    @Override
    @Transactional
    public Checkout checkout(Long checkinId, BigDecimal extraCharge, String paymentMethod, String remark, Long userId) {
        Checkin checkin = checkinService.getCheckinById(checkinId);

        LambdaQueryWrapper<Checkout> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.eq(Checkout::getCheckinId, checkinId);
        if (checkoutMapper.selectCount(existingWrapper) > 0) {
            throw new BusinessException("该入住记录已退房");
        }

        LocalDateTime actualCheckout = LocalDateTime.now();
        LocalDateTime actualCheckin = checkin.getActualCheckin();
        
        long days = ChronoUnit.DAYS.between(actualCheckin.toLocalDate(), actualCheckout.toLocalDate());
        if (days == 0) {
            days = 1;
        }

        Room room = roomService.getRoomById(checkin.getRoomId());
        RoomType roomType = roomTypeService.getRoomTypeById(room.getRoomTypeId());
        
        BigDecimal roomCharge = roomType.getPrice().multiply(BigDecimal.valueOf(days));
        if (extraCharge == null) {
            extraCharge = BigDecimal.ZERO;
        }
        BigDecimal totalAmount = roomCharge.add(extraCharge);
        
        BigDecimal depositRefund = BigDecimal.ZERO;
        if (checkin.getDeposit() != null) {
            depositRefund = checkin.getDeposit().subtract(totalAmount);
            if (depositRefund.compareTo(BigDecimal.ZERO) < 0) {
                depositRefund = BigDecimal.ZERO;
            }
        }

        Checkout checkout = new Checkout();
        checkout.setBookingId(checkin.getBookingId());
        checkout.setCheckinId(checkinId);
        checkout.setRoomId(checkin.getRoomId());
        checkout.setActualCheckout(actualCheckout);
        checkout.setDays((int) days);
        checkout.setRoomCharge(roomCharge);
        checkout.setExtraCharge(extraCharge);
        checkout.setTotalAmount(totalAmount);
        checkout.setDepositRefund(depositRefund);
        checkout.setPaymentMethod(paymentMethod);
        checkout.setRemark(remark);
        checkout.setCreatedBy(userId);
        checkout.setCreatedAt(LocalDateTime.now());

        checkoutMapper.insert(checkout);

        roomService.updateRoomStatus(checkin.getRoomId(), "CLEANING");

        if (checkin.getBookingId() != null) {
            Booking booking = bookingService.getBookingById(checkin.getBookingId());
            booking.setStatus("CHECKED_OUT");
            bookingService.updateBooking(booking);
        }

        CleaningTask cleaningTask = new CleaningTask();
        cleaningTask.setTaskNo(cleaningTaskService.generateTaskNo());
        cleaningTask.setRoomId(checkin.getRoomId());
        cleaningTask.setBookingId(checkin.getBookingId());
        cleaningTask.setTaskType("CHECKOUT");
        cleaningTask.setStatus("PENDING");
        cleaningTask.setPriority("HIGH");
        cleaningTask.setAssignedAt(LocalDateTime.now());
        cleaningTask.setCreatedBy(userId);
        cleaningTask.setCreatedAt(LocalDateTime.now());
        cleaningTask.setUpdatedAt(LocalDateTime.now());
        cleaningTaskService.addCleaningTask(cleaningTask);

        enrichCheckout(checkout);
        return checkout;
    }
}
