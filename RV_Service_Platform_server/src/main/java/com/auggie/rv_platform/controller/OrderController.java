package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.Order;
import com.auggie.rv_platform.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 创建订单
    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer tenantId = Integer.parseInt(params.get("tenantId"));
            Integer vehicleId = Integer.parseInt(params.get("vehicleId"));
            String startDate = params.get("startDate");
            String endDate = params.get("endDate");

            Order order = orderService.createOrder(tenantId, vehicleId, startDate, endDate);

            if (order != null) {
                result.put("success", true);
                result.put("orderId", order.getOrderId());
                result.put("orderNumber", order.getOrderNumber());
                result.put("totalAmount", order.getTotalAmount());
            } else {
                result.put("success", false);
                result.put("message", "创建订单失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "创建订单异常: " + e.getMessage());
        }
        return result;
    }

    // 查询租户订单
    @GetMapping("/list")
    public Map<String, Object> getTenantOrders(@RequestParam Integer tenantId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderService.getTenantOrders(tenantId);
            result.put("success", true);
            result.put("data", orders);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询订单失败: " + e.getMessage());
        }
        return result;
    }

    // 更新订单支付状态
    @PostMapping("/pay/{orderId}")
    public Map<String, Object> updatePaymentStatus(@PathVariable Integer orderId,
                                                   @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String status = params.get("status"); // "paid" 或 "pending"
            boolean success = orderService.updateOrderStatus(orderId, status);

            result.put("success", success);
            result.put("message", success ? "支付状态更新成功" : "支付状态更新失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新支付状态异常: " + e.getMessage());
        }
        return result;
    }

    // 获取车主的订单列表
    @GetMapping("/owner/list")
    public Map<String, Object> getOwnerOrders(@RequestParam Integer ownerId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderService.getOwnerOrders(ownerId);
            result.put("success", true);
            result.put("data", orders);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询订单失败: " + e.getMessage());
        }
        return result;
    }

    // 获取系统所有订单（管理员）
    @GetMapping("/admin/list")
    public Map<String,Object> getAllOrders(@RequestParam(required = false) String status,
                                           @RequestParam(required = false) String tenantInfo,
                                           @RequestParam(required = false) String vehicleInfo,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size){
        Map<String,String> params = new HashMap<>();
        if(status!=null)       params.put("status",status);
        if(tenantInfo!=null)   params.put("tenantInfo",tenantInfo);
        if(vehicleInfo!=null)  params.put("vehicleInfo",vehicleInfo);

        int total = orderService.countOrders(params);
        List<Order> rows = orderService.searchOrders(params,(page-1)*size,size);

        Map<String,Object> ret = new HashMap<>();
        ret.put("total", total);
        ret.put("rows",  rows);
        ret.put("pages", (total+size-1)/size);
        ret.put("current", page);
        return ret;
    }

    // 更新订单状态（车主/管理员）
    @PostMapping("/{orderId}/status")
    public Map<String, Object> updateOrderStatus(@PathVariable Integer orderId,
                                                 @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String status = params.get("status");
            boolean success = orderService.updateOrderStatus(orderId, status);
            result.put("success", success);
            result.put("message", success ? "状态更新成功" : "状态更新失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{orderId}")
    public Map<String, Object> deleteOrder(@PathVariable Integer orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.deleteOrder(orderId);
            result.put("success", success);
            result.put("message", success ? "订单删除成功" : "订单删除失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}