package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.Vehicle;
import com.auggie.rv_platform.mapper.VehicleMapper;
import com.auggie.rv_platform.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner/vehicles")
public class VehicleController {
    @Autowired
    private VehicleService vehicleService;

    @PostMapping("/findBySearch")
    public List<Vehicle> findBySearch(@RequestBody Map<String, String> map) {
        return vehicleService.findBySearch(map);
    }

    @GetMapping("/findById/{vehicleId}")
    public Vehicle findById(@PathVariable Integer vehicleId) {
        return vehicleService.findById(vehicleId);
    }

    @PostMapping("/add")
    public Map<String, Object> addVehicle(@RequestBody Vehicle vehicle) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = vehicleService.insertVehicle(vehicle);
            result.put("success", success);
            if (success) {
                result.put("vehicleId", vehicle.getVehicleId());
            }
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public boolean updateVehicle(@RequestBody Vehicle vehicle) {
        System.out.println("正在更新车辆: " + vehicle);
        return vehicleService.updateById(vehicle);
    }

    @DeleteMapping("/{vehicleId}")
    public boolean deleteVehicle(@PathVariable("vehicleId") Integer vehicleId) {
        System.out.println("正在删除车辆 vehicleId: " + vehicleId);
        return vehicleService.deleteVehicleWithSession(vehicleId);
    }

    @GetMapping("/list")
    public List<Vehicle> getOwnerVehicles(@RequestParam(required = false) Integer ownerId) {
        if (ownerId != null) {
            return vehicleService.findBySearch(ownerId);
        }
        return List.of();
    }

    // 获取待审核车辆列表（管理员）
    @GetMapping("/pending")
    public List<Vehicle> getPendingVehicles() {
        return vehicleService.findPendingVehicles();
    }

    // 审核车辆（管理员修改状态）
    @PostMapping("/review/{vehicleId}")
    public Map<String, Object> reviewVehicle(@PathVariable Integer vehicleId,
                                             @RequestBody Map<String, String> reviewData) {
        Map<String, Object> result = new HashMap<>();
        try {
            String newStatus = reviewData.get("status");

            if (!Arrays.asList("active", "inactive", "suspended", "pending").contains(newStatus)) {
                result.put("success", false);
                result.put("message", "无效的状态值");
                return result;
            }

            Vehicle vehicle = new Vehicle();
            vehicle.setVehicleId(vehicleId);
            vehicle.setStatus(newStatus);

            boolean success = vehicleService.updateById(vehicle);
            result.put("success", success);
            result.put("message", success ? "审核成功" : "审核失败");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "审核异常: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/rentable")
    public List<Vehicle> getRentableVehicles() {
        return vehicleService.findRentableVehicles();
    }

    @GetMapping("/rentable/search")
    public List<Vehicle> getRentableVehiclesBySearch(@RequestParam Map<String, String> searchParams) {
        System.out.println("搜索参数: " + searchParams);
        return vehicleService.findRentableVehiclesBySearch(searchParams);
    }
}