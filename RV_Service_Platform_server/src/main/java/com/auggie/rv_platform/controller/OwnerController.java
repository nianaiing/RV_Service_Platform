package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.service.OwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    @Autowired
    private OwnerService ownerService;

    // 仪表盘数据
    @GetMapping("/dashboard")
    public Map<String, Object> getDashboardData(@RequestParam Integer ownerId) {
        return ownerService.getDashboardData(ownerId);
    }

    // 最近订单
    @GetMapping("/orders/recent")
    public List<Map<String, Object>> getRecentOrders(@RequestParam Integer ownerId) {
        return ownerService.getRecentOrders(ownerId);
    }
}