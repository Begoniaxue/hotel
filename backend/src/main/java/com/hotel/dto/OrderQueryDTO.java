package com.hotel.dto;

import com.hotel.common.PageQuery;

import java.time.LocalDate;

public class OrderQueryDTO extends PageQuery {
    private String keyword;
    private String status;
    private String tag;
    private LocalDate startDate;
    private LocalDate endDate;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
