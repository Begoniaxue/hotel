package com.hotel.dto;

import java.util.List;

public class BatchTagDTO {
    private List<Long> ids;
    private String tag;
    private Boolean remove;

    public List<Long> getIds() { return ids; }
    public void setIds(List<Long> ids) { this.ids = ids; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public Boolean getRemove() { return remove; }
    public void setRemove(Boolean remove) { this.remove = remove; }
}
