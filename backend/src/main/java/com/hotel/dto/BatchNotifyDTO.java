package com.hotel.dto;

import java.util.List;

public class BatchNotifyDTO {
    private List<Long> ids;
    private String content;

    public List<Long> getIds() { return ids; }
    public void setIds(List<Long> ids) { this.ids = ids; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
