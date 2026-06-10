package com.hotel.dto;

import java.time.LocalDate;

public class ExtendStayRequest {
    private Long checkinId;
    private LocalDate newExpectedCheckout;

    public Long getCheckinId() { return checkinId; }
    public void setCheckinId(Long checkinId) { this.checkinId = checkinId; }
    public LocalDate getNewExpectedCheckout() { return newExpectedCheckout; }
    public void setNewExpectedCheckout(LocalDate newExpectedCheckout) { this.newExpectedCheckout = newExpectedCheckout; }
}
