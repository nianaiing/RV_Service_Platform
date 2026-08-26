package com.auggie.rv_platform.service;

import com.auggie.rv_platform.mapper.VehicleMapper;
import com.auggie.rv_platform.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OwnerService {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private OrderMapper orderMapper;

    // 获取仪表盘统计数据
    public Map<String, Object> getDashboardData(Integer ownerId) {
        Map<String, Object> stats = new HashMap<>();

        // 车辆总数
        Integer totalVehicles = vehicleMapper.countByOwnerId(ownerId);
        stats.put("totalVehicles", totalVehicles != null ? totalVehicles : 0);

        // 待处理订单数
        Integer pendingOrders = orderMapper.countPendingByOwnerId(ownerId);
        stats.put("pendingOrders", pendingOrders);

        // 本月收入
        Double monthlyIncome = orderMapper.sumMonthlyIncome(ownerId);
        stats.put("monthlyIncome", monthlyIncome != null ? monthlyIncome : 0);

        stats.put("unreadMessages", 0);

        return stats;
    }

    // 获取最近订单（最近5条）
    public List<Map<String, Object>> getRecentOrders(Integer ownerId) {
        return orderMapper.findRecentByOwnerId(ownerId, 5);
    }
}