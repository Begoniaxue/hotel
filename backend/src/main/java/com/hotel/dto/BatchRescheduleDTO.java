package com.hotel.dto;

import java.time.LocalDate;
import java.util.List;

public class BatchRescheduleDTO {
    private List<Long> ids;
    private LocalDate newCheckinDate;
    private LocalDate newCheckoutDate;

    public List<Long> getIds() { return ids; }
    public void setIds(List<Long> ids) { this.ids = ids; }
    public LocalDate getNewCheckinDate() { return newCheckinDate; }
    public void setNewCheckinDate(LocalDate newCheckinDate) { this.newCheckinDate = newCheckinDate; }
    public LocalDate getNewCheckoutDate() { return newCheckoutDate; }
    public void setNewCheckoutDate(LocalDate newCheckoutDate) { this.newCheckoutDate = newCheckoutDate; }
}
