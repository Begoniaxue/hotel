package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.dto.CheckoutRequest;
import com.hotel.entity.Checkout;
import com.hotel.service.CheckoutService;
import com.hotel.util.SecurityUtil;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/checkouts")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GetMapping("/{id}")
    public Result<Checkout> getCheckoutById(@PathVariable Long id) {
        return Result.success(checkoutService.getCheckoutById(id));
    }

    @GetMapping("/page")
    public Result<Page<Checkout>> getCheckoutPage(PageQuery pageQuery) {
        return Result.success(checkoutService.getCheckoutPage(pageQuery));
    }

    @PostMapping
    public Result<Checkout> checkout(@RequestBody CheckoutRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        Checkout checkout = checkoutService.checkout(
            request.getCheckinId(),
            request.getExtraCharge(),
            request.getPaymentMethod(),
            request.getRemark(),
            userId
        );
        return Result.success(checkout);
    }
}
