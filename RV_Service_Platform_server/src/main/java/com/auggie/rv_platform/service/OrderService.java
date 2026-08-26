package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.Order;
import com.auggie.rv_platform.mapper.OrderMapper;
import com.auggie.rv_platform.mapper.VehicleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    // 创建订单
    public Order createOrder(Integer tenantId, Integer vehicleId, String startDate, String endDate) {
        // 计算天数和金额
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        int days = (int) ChronoUnit.DAYS.between(start, end) + 1;

        // 获取车辆价格
        com.auggie.rv_platform.entity.Vehicle vehicle = vehicleMapper.findById(vehicleId);
        BigDecimal totalAmount = vehicle.getDailyPrice().multiply(new BigDecimal(days));

        // 生成订单号
        String orderNumber = generateOrderNumber();

        // 创建订单
        Order order = new Order();
        order.setOrderNumber(orderNumber);
        order.setTenantId(tenantId);
        order.setVehicleId(vehicleId);
        order.setStartDate(startDate);
        order.setEndDate(endDate);
        order.setTotalDays(days);
        order.setTotalAmount(totalAmount);
        order.setOrderStatus("pending"); // 初始状态为待确认
        order.setPickupLocation(vehicle.getAddress());

        boolean success = orderMapper.insertOrder(order);
        return success ? order : null;
    }

    // 查询租户订单
    public List<Order> getTenantOrders(Integer tenantId) {
        return orderMapper.findByTenantId(tenantId);
    }

    // 更新订单状态
    public boolean updateOrderStatus(Integer orderId, String status) {
        // 验证状态合法性
        List<String> validStatuses = Arrays.asList(
                "pending", "confirmed", "paid", "active", "completed", "cancelled", "refunded"
        );
        if (!validStatuses.contains(status)) {
            throw new IllegalArgumentException("无效的状态值: " + status);
        }

        int affectedRows = orderMapper.updatePaymentStatus(orderId, status);
        return affectedRows > 0; // 大于0表示更新成功
    }

    // 生成唯一订单号
    private String generateOrderNumber() {
        return "RV" + System.currentTimeMillis() + new Random().nextInt(1000);
    }

    public List<Order> getOwnerOrders(Integer ownerId) {
        return orderMapper.findByOwnerId(ownerId);
    }

    public List<Order> searchOrders(Map<String, String> params) {
        return orderMapper.searchOrders(params);
    }

    public boolean deleteOrder(Integer orderId) {
        try {
            int affectedRows = orderMapper.deleteById(orderId);
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }}

    public int countOrders(Map<String,String> params){
        return orderMapper.countOrders(params);
    }

    public List<Order> searchOrders(Map<String,String> params,int offset,int limit){
        return orderMapper.searchOrders(params,offset,limit);
    }
}