package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.Vehicle;
import com.auggie.rv_platform.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AdminVehicleService {

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private VehicleImageMapper vehicleImageMapper;

    @Autowired
    private MessageMapper messageMapper;


    // 获取所有车辆信息，包含车主和当前租客信息
    public List<Vehicle> getAllVehiclesWithOwnerAndTenant(Map<String, String> params) {
        String status = params.get("status");
        String ownerInfo = params.get("ownerInfo");
        List<Vehicle> vehicles = vehicleMapper.findBySearchWithOwner(status, ownerInfo);

        for (Vehicle vehicle : vehicles) {
            Map<String, Object> orderInfo = orderMapper.findLatestPaidOrderByVehicleId(vehicle.getVehicleId());

            if (orderInfo != null) {
                Integer tenantId = (Integer) orderInfo.get("tenant_id");
                if (tenantId != null) {
                    Map<String, Object> tenantInfo = userMapper.findBasicInfoById(tenantId);
                    if (tenantInfo != null) {
                        vehicle.setTenantName((String) tenantInfo.get("real_name"));
                        vehicle.setTenantPhone((String) tenantInfo.get("phone"));
                    }
                }
                vehicle.setCurrentOrderStatus("已出租");
            } else {
                vehicle.setTenantName("未出租");
                vehicle.setTenantPhone("-");
                vehicle.setCurrentOrderStatus("待租");
            }
        }

        return vehicles;
    }

        @Transactional(rollbackFor = Exception.class)
        public boolean deleteVehicle(Integer vehicleId) {
            System.out.println("开始删除车辆 ID: " + vehicleId);

            try {
                int deletedSessions = chatSessionMapper.deleteByVehicleId(vehicleId);
                System.out.println("删除聊天会话数量: " + deletedSessions);

                vehicleImageMapper.deleteByVehicleId(vehicleId);

                orderMapper.deleteByVehicleId(vehicleId);

                int deletedVehicle = vehicleMapper.deleteById(vehicleId);
                return deletedVehicle > 0;

            } catch (Exception e) {
                System.err.println("删除失败: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteVehicleWithSession(Integer vehicleId) {
        int r0 = messageMapper.deleteByVehicleId(vehicleId);
        int r1 = chatSessionMapper.deleteByVehicleId(vehicleId);
        boolean r2 = orderMapper.deleteByVehicleId(vehicleId);
        boolean r3 = vehicleImageMapper.deleteByVehicleId(vehicleId);
        int r4 = vehicleMapper.deleteById(vehicleId);

        log.info("删除车辆 {} 完成：消息{}条，会话{}条，订单{}条，图片{}条，车辆{}条",
                vehicleId, r0, r1, r2, r3, r4);
        return r4 > 0;
    }
}