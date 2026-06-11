package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("checkins")
public class Checkin {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("booking_id")
    private Long bookingId;
    
    @TableField("room_id")
    private Long roomId;
    
    @TableField("guest_name")
    private String guestName;
    
    @TableField("guest_phone")
    private String guestPhone;
    
    @TableField("guest_id_card")
    private String guestIdCard;
    
    @TableField("actual_checkin")
    private LocalDateTime actualCheckin;
    
    @TableField("expected_checkout")
    private LocalDate expectedCheckout;
    
    @TableField("deposit")
    private BigDecimal deposit;
    
    @TableField("remark")
    private String remark;
    
    @TableField("created_by")
    private Long createdBy;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private Room room;

    @TableField(exist = false)
    private Booking booking;

    @TableField(exist = false)
    private LocalDateTime actualCheckout;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }
    public String getGuestIdCard() { return guestIdCard; }
    public void setGuestIdCard(String guestIdCard) { this.guestIdCard = guestIdCard; }
    public LocalDateTime getActualCheckin() { return actualCheckin; }
    public void setActualCheckin(LocalDateTime actualCheckin) { this.actualCheckin = actualCheckin; }
    public LocalDate getExpectedCheckout() { return expectedCheckout; }
    public void setExpectedCheckout(LocalDate expectedCheckout) { this.expectedCheckout = expectedCheckout; }
    public BigDecimal getDeposit() { return deposit; }
    public void setDeposit(BigDecimal deposit) { this.deposit = deposit; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public LocalDateTime getActualCheckout() { return actualCheckout; }
    public void setActualCheckout(LocalDateTime actualCheckout) { this.actualCheckout = actualCheckout; }
}
