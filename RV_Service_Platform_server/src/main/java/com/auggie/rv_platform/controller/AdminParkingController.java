package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.ParkingLot;
import com.auggie.rv_platform.service.ParkingLotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/parkings")
public class AdminParkingController {

    @Autowired
    private ParkingLotService parkingLotService;

    // 获取待审核停车场列表
    @GetMapping("/pending")
    public Map<String, Object> getPendingParkings() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ParkingLot> list = parkingLotService.getParkingList("pending");
            result.put("success", true);
            result.put("data", list);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    // 审核停车场
    @PostMapping("/review/{parkingId}")
    public Map<String, Object> reviewParking(@PathVariable Integer parkingId,
                                             @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String status = params.get("status");
            boolean success = parkingLotService.reviewParkingLot(parkingId, status);
            result.put("success", success);
            result.put("message", success ? "审核成功" : "审核失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审核失败: " + e.getMessage());
        }
        return result;
    }

    // 编辑停车场信息
    @PostMapping("/update")
    public Map<String, Object> updateParking(@RequestBody ParkingLot parkingLot) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = parkingLotService.updateParkingLot(parkingLot);
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    // 删除停车场
    @DeleteMapping("/{parkingId}")
    public Map<String, Object> deleteParking(@PathVariable Integer parkingId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = parkingLotService.deleteParkingLot(parkingId);
            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/list")
    public Map<String, Object> getApprovedParkings() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ParkingLot> approvedList = parkingLotService.getParkingList("approved");
            List<ParkingLot> rejectedList = parkingLotService.getParkingList("rejected");
            approvedList.addAll(rejectedList);
            result.put("success", true);
            result.put("data", approvedList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }
}
