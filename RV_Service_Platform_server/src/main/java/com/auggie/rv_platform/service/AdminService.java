package com.auggie.rv_platform.service;

import com.auggie.rv_platform.mapper.ParkingLotMapper;
import com.auggie.rv_platform.mapper.UserMapper;
import com.auggie.rv_platform.mapper.VehicleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ParkingLotMapper parkingLotMapper;

    public Map<String, Object> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();

        // 车辆总数
        Integer totalVehicles = vehicleMapper.countAllVehicles();
        stats.put("totalVehicles", totalVehicles != null ? totalVehicles : 0);

        // 租户数量
        Integer totalTenants = userMapper.countByRole("tenant");
        stats.put("totalTenants", totalTenants != null ? totalTenants : 0);

        // 车主数量
        Integer totalOwners = userMapper.countByRole("owner");
        stats.put("totalOwners", totalOwners != null ? totalOwners : 0);

        return stats;
    }

    public List<Map<String, Object>> getPendingReviews() {
        return vehicleMapper.findPendingVehicle();
    }


    public List<Map<String, Object>> getPendingParkingReviews() {
        return parkingLotMapper.findPendingParking();
    }
}