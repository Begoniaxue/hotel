package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.dto.ExtendStayRequest;
import com.hotel.entity.Checkin;
import com.hotel.service.CheckinService;
import com.hotel.util.SecurityUtil;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/checkins")
public class CheckinController {

    private final CheckinService checkinService;

    public CheckinController(CheckinService checkinService) {
        this.checkinService = checkinService;
    }

    @GetMapping("/{id}")
    public Result<Checkin> getCheckinById(@PathVariable Long id) {
        return Result.success(checkinService.getCheckinById(id));
    }

    @GetMapping("/page")
    public Result<Page<Checkin>> getCheckinPage(PageQuery pageQuery) {
        return Result.success(checkinService.getCheckinPage(pageQuery));
    }

    @PostMapping
    public Result<Void> checkin(@RequestBody Checkin checkin) {
        checkin.setCreatedBy(SecurityUtil.getCurrentUserId());
        checkinService.checkin(checkin);
        return Result.success();
    }

    @PostMapping("/extend")
    public Result<Void> extendStay(@RequestBody ExtendStayRequest request) {
        checkinService.extendStay(request.getCheckinId(), request.getNewExpectedCheckout());
        return Result.success();
    }
}
