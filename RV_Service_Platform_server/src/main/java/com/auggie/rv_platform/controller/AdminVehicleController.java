package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.Vehicle;
import com.auggie.rv_platform.service.AdminVehicleService;
import com.auggie.rv_platform.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/vehicles")
public class AdminVehicleController {

    @Autowired
    private AdminVehicleService adminVehicleService;

    // 管理员获取所有车辆列表（包含车主和租客信息）
    @GetMapping("/list")
    public List<Vehicle> getAllVehicles(@RequestParam(required = false) String status,
                                        @RequestParam(required = false) String brand,
                                        @RequestParam(required = false) String ownerInfo) {
        Map<String, String> params = new HashMap<>();
        if (status != null && !status.isEmpty()) {
            params.put("status", status);
        }
        if (brand != null && !brand.isEmpty()) {
            params.put("brand", brand);
        }
        if (ownerInfo != null && !ownerInfo.isEmpty()) {
            params.put("ownerInfo", ownerInfo);
        }
        return adminVehicleService.getAllVehiclesWithOwnerAndTenant(params);
    }

    // 删除车辆
    @DeleteMapping("/{vehicleId}")
    public Map<String, Object> deleteVehicle(@PathVariable Integer vehicleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = adminVehicleService.deleteVehicleWithSession(vehicleId);
            result.put("success", success);
            result.put("message", success ? "车辆删除成功" : "车辆删除失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}