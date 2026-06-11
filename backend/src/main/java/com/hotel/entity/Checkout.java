package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("checkouts")
public class Checkout {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("booking_id")
    private Long bookingId;
    
    @TableField("checkin_id")
    private Long checkinId;
    
    @TableField("room_id")
    private Long roomId;
    
    @TableField("actual_checkout")
    private LocalDateTime actualCheckout;
    
    @TableField("days")
    private Integer days;
    
    @TableField("room_charge")
    private BigDecimal roomCharge;
    
    @TableField("extra_charge")
    private BigDecimal extraCharge;
    
    @TableField("total_amount")
    private BigDecimal totalAmount;
    
    @TableField("deposit_refund")
    private BigDecimal depositRefund;
    
    @TableField("payment_method")
    private String paymentMethod;
    
    @TableField("remark")
    private String remark;
    
    @TableField("created_by")
    private Long createdBy;
    
    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private Room room;

    @TableField(exist = false)
    private Booking booking;

    @TableField(exist = false)
    private Checkin checkin;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getCheckinId() { return checkinId; }
    public void setCheckinId(Long checkinId) { this.checkinId = checkinId; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public LocalDateTime getActualCheckout() { return actualCheckout; }
    public void setActualCheckout(LocalDateTime actualCheckout) { this.actualCheckout = actualCheckout; }
    public Integer getDays() { return days; }
    public void setDays(Integer days) { this.days = days; }
    public BigDecimal getRoomCharge() { return roomCharge; }
    public void setRoomCharge(BigDecimal roomCharge) { this.roomCharge = roomCharge; }
    public BigDecimal getExtraCharge() { return extraCharge; }
    public void setExtraCharge(BigDecimal extraCharge) { this.extraCharge = extraCharge; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getDepositRefund() { return depositRefund; }
    public void setDepositRefund(BigDecimal depositRefund) { this.depositRefund = depositRefund; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public Checkin getCheckin() { return checkin; }
    public void setCheckin(Checkin checkin) { this.checkin = checkin; }
}
