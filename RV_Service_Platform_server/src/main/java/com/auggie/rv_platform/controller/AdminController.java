package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.Vehicle;
import com.auggie.rv_platform.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/stats")
    public Map<String, Object> getAdminStats() {
        return adminService.getAdminStats();
    }

    @GetMapping("/reviews/pending")
    public List<Map<String, Object>> getPendingReviews() {
        return adminService.getPendingReviews();
    }
    @GetMapping("/reviews/pending-parking")
    public List<Map<String,Object>> getPendingParkingReviews() {
        return adminService.getPendingParkingReviews();
    }
    }