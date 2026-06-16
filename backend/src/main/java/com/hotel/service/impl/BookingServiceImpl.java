package com.hotel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.dto.BatchCancelDTO;
import com.hotel.dto.BatchNotifyDTO;
import com.hotel.dto.BatchRescheduleDTO;
import com.hotel.dto.BatchTagDTO;
import com.hotel.dto.OrderQueryDTO;
import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.exception.BusinessException;
import com.hotel.mapper.BookingMapper;
import com.hotel.mapper.RoomTypeMapper;
import com.hotel.service.BookingService;
import com.hotel.service.RoomService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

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
        calculateUnitPrice(booking);
        maskIdCard(booking);
    }

    private void enrichBookings(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) return;
        Set<Long> roomIds = bookings.stream()
                .map(Booking::getRoomId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Room> roomMap = new HashMap<>();
        for (Long roomId : roomIds) {
            try {
                roomMap.put(roomId, roomService.getRoomById(roomId));
            } catch (Exception ignored) {}
        }

        Map<Long, RoomType> roomTypeMap = new HashMap<>();
        for (Room room : roomMap.values()) {
            if (room != null && room.getRoomTypeId() != null) {
                try {
                    roomTypeMap.put(room.getRoomTypeId(), roomTypeMapper.selectById(room.getRoomTypeId()));
                } catch (Exception ignored) {}
            }
        }

        for (Booking booking : bookings) {
            Room room = roomMap.get(booking.getRoomId());
            if (room != null) {
                RoomType roomType = roomTypeMap.get(room.getRoomTypeId());
                if (roomType != null) {
                    room.setRoomType(roomType);
                }
                booking.setRoom(room);
            }
            calculateUnitPrice(booking);
            maskIdCard(booking);
        }
    }

    private void calculateUnitPrice(Booking booking) {
        if (booking == null) return;
        if (booking.getDays() != null && booking.getDays() > 0
                && booking.getTotalAmount() != null) {
            BigDecimal dailyRate = booking.getTotalAmount()
                    .divide(BigDecimal.valueOf(booking.getDays()), 2, BigDecimal.ROUND_HALF_UP);
            booking.setUnitPrice(dailyRate);
        } else if (booking.getRoom() != null && booking.getRoom().getRoomType() != null) {
            booking.setUnitPrice(booking.getRoom().getRoomType().getPrice());
        }
    }

    private void maskIdCard(Booking booking) {
        if (booking == null || booking.getGuestIdCard() == null) return;
        String idCard = booking.getGuestIdCard();
        if (idCard.length() >= 10) {
            String masked = idCard.substring(0, 6)
                    + "********"
                    + idCard.substring(idCard.length() - 4);
            booking.setGuestIdCard(masked);
        } else if (idCard.length() >= 8) {
            String masked = idCard.substring(0, 2)
                    + "****"
                    + idCard.substring(idCard.length() - 2);
            booking.setGuestIdCard(masked);
        }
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
               .ne(Booking::getStatus, "CANCELLED")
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
        if (checkDateConflict(booking.getRoomId(), booking.getCheckinDate(), booking.getCheckoutDate(), null)) {
            throw new BusinessException("该房间在所选时间段内已有预订");
        }

        int days = (int) ChronoUnit.DAYS.between(booking.getCheckinDate(), booking.getCheckoutDate());
        booking.setDays(days);

        RoomType roomType = roomTypeMapper.selectById(
            roomService.getRoomById(booking.getRoomId()).getRoomTypeId()
        );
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
        wrapper.ge(Booking::getCheckinDate, startDate)
               .le(Booking::getCheckoutDate, endDate)
               .ne(Booking::getStatus, "CANCELLED")
               .orderByDesc(Booking::getCreatedAt);
        List<Booking> bookings = bookingMapper.selectList(wrapper);
        enrichBookings(bookings);
        return bookings;
    }

    @Override
    public Page<Booking> searchOrders(OrderQueryDTO query) {
        Page<Booking> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Booking> wrapper = new LambdaQueryWrapper<>();

        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            String keyword = "%" + query.getKeyword().trim() + "%";
            wrapper.and(w -> w
                    .like(Booking::getBookingNo, query.getKeyword().trim())
                    .or().like(Booking::getGuestName, query.getKeyword().trim())
                    .or().like(Booking::getGuestPhone, query.getKeyword().trim())
            );
        }

        if (query.getStatus() != null && !query.getStatus().trim().isEmpty()) {
            wrapper.eq(Booking::getStatus, query.getStatus().trim());
        }

        if (query.getTag() != null && !query.getTag().trim().isEmpty()) {
            wrapper.like(Booking::getTags, query.getTag().trim());
        }

        if (query.getStartDate() != null) {
            wrapper.ge(Booking::getCheckinDate, query.getStartDate());
        }

        if (query.getEndDate() != null) {
            wrapper.le(Booking::getCheckoutDate, query.getEndDate());
        }

        wrapper.orderByDesc(Booking::getCreatedAt);
        Page<Booking> result = bookingMapper.selectPage(page, wrapper);
        enrichBookings(result.getRecords());
        return result;
    }

    @Override
    public void batchCancel(BatchCancelDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            throw new BusinessException("请选择要取消的订单");
        }
        List<Booking> bookings = bookingMapper.selectBatchIds(dto.getIds());
        if (bookings.isEmpty()) {
            throw new BusinessException("订单不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings) {
            if ("PENDING".equals(booking.getStatus())) {
                booking.setStatus("CANCELLED");
                booking.setUpdatedAt(now);
                bookingMapper.updateById(booking);
            }
        }
    }

    @Override
    public void batchReschedule(BatchRescheduleDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            throw new BusinessException("请选择要改期的订单");
        }
        if (dto.getNewCheckinDate() == null || dto.getNewCheckoutDate() == null) {
            throw new BusinessException("请选择新的入住和退房日期");
        }
        if (dto.getNewCheckinDate().isAfter(dto.getNewCheckoutDate())
                || dto.getNewCheckinDate().isEqual(dto.getNewCheckoutDate())) {
            throw new BusinessException("入住日期必须早于退房日期");
        }

        List<Booking> bookings = bookingMapper.selectBatchIds(dto.getIds());
        if (bookings.isEmpty()) {
            throw new BusinessException("订单不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings) {
            if (!"PENDING".equals(booking.getStatus())) {
                continue;
            }
            if (checkDateConflict(booking.getRoomId(), dto.getNewCheckinDate(),
                    dto.getNewCheckoutDate(), booking.getId())) {
                throw new BusinessException("房间 " + (booking.getRoomId() != null ? booking.getRoomId() : "")
                        + " 在所选日期已有预订，改期失败");
            }
            int days = (int) ChronoUnit.DAYS.between(dto.getNewCheckinDate(), dto.getNewCheckoutDate());
            booking.setCheckinDate(dto.getNewCheckinDate());
            booking.setCheckoutDate(dto.getNewCheckoutDate());
            booking.setDays(days);
            RoomType roomType = null;
            if (booking.getRoomId() != null) {
                try {
                    Room room = roomService.getRoomById(booking.getRoomId());
                    if (room != null) {
                        roomType = roomTypeMapper.selectById(room.getRoomTypeId());
                    }
                } catch (Exception ignored) {}
            }
            if (roomType != null) {
                booking.setTotalAmount(roomType.getPrice().multiply(BigDecimal.valueOf(days)));
            }
            booking.setUpdatedAt(now);
            bookingMapper.updateById(booking);
        }
    }

    @Override
    public void batchSetTags(BatchTagDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            throw new BusinessException("请选择要操作的订单");
        }
        if (dto.getTag() == null || dto.getTag().trim().isEmpty()) {
            throw new BusinessException("请选择标签");
        }
        String tag = dto.getTag().trim();
        List<Booking> bookings = bookingMapper.selectBatchIds(dto.getIds());
        if (bookings.isEmpty()) {
            throw new BusinessException("订单不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        for (Booking booking : bookings) {
            String existingTags = booking.getTags() == null ? "" : booking.getTags();
            List<String> tagList = existingTags.isEmpty()
                    ? new ArrayList<>()
                    : new ArrayList<>(Arrays.asList(existingTags.split(",")));

            if (dto.getRemove() != null && dto.getRemove()) {
                tagList.remove(tag);
            } else {
                if (!tagList.contains(tag)) {
                    tagList.add(tag);
                }
            }
            booking.setTags(String.join(",", tagList));
            booking.setUpdatedAt(now);
            bookingMapper.updateById(booking);
        }
    }

    @Override
    public void batchSendNotification(BatchNotifyDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            throw new BusinessException("请选择要发送通知的订单");
        }
        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new BusinessException("请输入通知内容");
        }
        List<Booking> bookings = bookingMapper.selectBatchIds(dto.getIds());
        if (bookings.isEmpty()) {
            throw new BusinessException("订单不存在");
        }
        System.out.println("=== 批量发送通知 ===");
        System.out.println("通知内容: " + dto.getContent());
        for (Booking booking : bookings) {
            System.out.println("发送给 [" + booking.getGuestName() + "] "
                    + (booking.getGuestPhone() != null ? booking.getGuestPhone() : "")
                    + " - 预订号: " + booking.getBookingNo());
        }
    }

    @Override
    public void setTag(Long id, String tag, Boolean remove) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预订不存在");
        }
        if (tag == null || tag.trim().isEmpty()) {
            throw new BusinessException("标签不能为空");
        }
        tag = tag.trim();
        String existingTags = booking.getTags() == null ? "" : booking.getTags();
        List<String> tagList = existingTags.isEmpty()
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(existingTags.split(",")));

        if (remove != null && remove) {
            tagList.remove(tag);
        } else {
            if (!tagList.contains(tag)) {
                tagList.add(tag);
            }
        }
        booking.setTags(String.join(",", tagList));
        booking.setUpdatedAt(LocalDateTime.now());
        bookingMapper.updateById(booking);
    }
}
