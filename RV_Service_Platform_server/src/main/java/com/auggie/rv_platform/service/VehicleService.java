package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.Vehicle;
import com.auggie.rv_platform.mapper.ChatSessionMapper;
import com.auggie.rv_platform.mapper.OrderMapper;
import com.auggie.rv_platform.mapper.VehicleImageMapper;
import com.auggie.rv_platform.mapper.VehicleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class VehicleService {
    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private VehicleImageMapper vehicleImageMapper;

    public List<Vehicle> findBySearch(Map<String, String> map) {
        Integer ownerId = null;
        String brand = null;
        String licensePlate = null;
        String status = null;

        if (map.containsKey("ownerId")) {
            try {
                ownerId = Integer.parseInt(map.get("ownerId"));
            } catch (Exception e) {
                System.out.println("ownerId格式错误: " + e.getMessage());
            }
        }
        if (map.containsKey("searchText")) {
            brand = map.get("searchText");
        }
        if (map.containsKey("licensePlate")) {
            licensePlate = map.get("licensePlate");
        }
        if (map.containsKey("status")) {
            status = map.get("status");
        }

        return vehicleMapper.findBySearch(ownerId, brand, licensePlate, status);
    }

    public List<Vehicle> findBySearch(Integer ownerId) {
        return vehicleMapper.findBySearch(ownerId, null, null, null);
    }

    public Vehicle findById(Integer vehicleId) {
        return vehicleMapper.findById(vehicleId);
    }

    public boolean updateById(Vehicle vehicle) {
        return vehicleMapper.updateById(vehicle) > 0;
    }

    public boolean deleteById(Integer vehicleId) {
        return vehicleMapper.deleteById(vehicleId) > 0;

    }

    public List<Vehicle> findPendingVehicles() {
        return vehicleMapper.findPendingVehicles();
    }

    public List<Vehicle> findRentableVehicles() {
        return vehicleMapper.findBySearch(null, null, null, "active");
    }

    public List<Vehicle> findRentableVehiclesBySearch(Map<String, String> searchParams) {
        String vehicleType = searchParams.get("vehicleType");
        String brand = searchParams.get("brand");
        String fuelType = searchParams.get("fuelType");
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;

        try {
            if (searchParams.containsKey("minPrice") && !searchParams.get("minPrice").isEmpty()) {
                minPrice = new BigDecimal(searchParams.get("minPrice"));
            }
            if (searchParams.containsKey("maxPrice") && !searchParams.get("maxPrice").isEmpty()) {
                maxPrice = new BigDecimal(searchParams.get("maxPrice"));
            }
        } catch (Exception e) {
            System.out.println("价格参数格式错误: " + e.getMessage());
        }

        return vehicleMapper.findRentableBySearch(vehicleType, brand, fuelType, minPrice, maxPrice);
    }

    public boolean insertVehicle(Vehicle vehicle) {
        if (vehicleMapper.countByLicensePlate(vehicle.getLicensePlate()) > 0) {
            throw new IllegalArgumentException("该车牌已被使用");
        }
        return vehicleMapper.insertVehicle(vehicle) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteVehicleWithSession(Integer vehicleId) {
        int r1 = chatSessionMapper.deleteByVehicleId(vehicleId);
        boolean r2 = orderMapper.deleteByVehicleId(vehicleId);
        boolean r3 = vehicleImageMapper.deleteByVehicleId(vehicleId);
        int r4 = vehicleMapper.deleteById(vehicleId);

        log.info("删除车辆 {} 完成：会话{}条，订单{}条，图片{}条，车辆{}条",
                vehicleId, r1, r2, r3, r4);
        return r4 > 0;
    }
}