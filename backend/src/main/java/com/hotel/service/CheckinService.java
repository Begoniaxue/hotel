package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Checkin;

import java.time.LocalDate;

public interface CheckinService {
    Checkin getCheckinById(Long id);
    Page<Checkin> getCheckinPage(PageQuery pageQuery);
    void checkin(Checkin checkin);
    void extendStay(Long checkinId, LocalDate newExpectedCheckout);
}
