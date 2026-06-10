package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.entity.Checkout;

import java.math.BigDecimal;

public interface CheckoutService {
    Checkout getCheckoutById(Long id);
    Page<Checkout> getCheckoutPage(PageQuery pageQuery);
    Checkout checkout(Long checkinId, BigDecimal extraCharge, String paymentMethod, String remark, Long userId);
}
