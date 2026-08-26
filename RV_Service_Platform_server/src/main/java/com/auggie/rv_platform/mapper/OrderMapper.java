package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@Mapper
public interface OrderMapper {

    // 创建订单
    boolean insertOrder(@Param("order") Order order);

    // 根据租户ID查询订单
    List<Order> findByTenantId(@Param("tenantId") Integer tenantId);

    // 更新订单支付状态
    int updatePaymentStatus(@Param("orderId") Integer orderId,
                            @Param("status") String status);

    // 根据ID查询订单
    Order findById(@Param("orderId") Integer orderId);

    // 统计待处理订单
    @Select("SELECT COUNT(*) FROM orders WHERE vehicle_id IN " +
            "(SELECT vehicle_id FROM vehicles WHERE owner_id = #{ownerId}) " +
            "AND order_status = 'pending'")
    Integer countPendingByOwnerId(@Param("ownerId") Integer ownerId);

    // 统计本月收入
    @Select("SELECT SUM(total_amount) FROM orders WHERE vehicle_id IN " +
            "(SELECT vehicle_id FROM vehicles WHERE owner_id = #{ownerId}) " +
            "AND order_status IN ('paid', 'active', 'completed') " +
            "AND MONTH(created_at) = MONTH(CURRENT_DATE)")
    Double sumMonthlyIncome(@Param("ownerId") Integer ownerId);

    // 获取最近订单
    @Select("SELECT o.*, v.brand, v.model, u.real_name as tenant_name " +
            "FROM orders o " +
            "JOIN vehicles v ON o.vehicle_id = v.vehicle_id " +
            "JOIN users u ON o.tenant_id = u.user_id " +
            "WHERE v.owner_id = #{ownerId} " +
            "ORDER BY o.created_at DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> findRecentByOwnerId(@Param("ownerId") Integer ownerId,
                                                  @Param("limit") Integer limit);

    @Select("SELECT o.tenant_id, o.order_status " +
            "FROM orders o " +
            "WHERE o.vehicle_id = #{vehicleId} " +
            "AND o.order_status IN ('paid', 'active', 'completed') " +
            "ORDER BY o.created_at DESC " +
            "LIMIT 1")
    @ResultType(Map.class)
    Map<String, Object> findLatestPaidOrderByVehicleId(@Param("vehicleId") Integer vehicleId);

    boolean deleteByVehicleId(@Param("vehicleId") Integer vehicleId);

    // 获取车主的所有订单
    List<Order> findByOwnerId(@Param("ownerId") Integer ownerId);

    // 统计车主各状态订单数量
    @Select("SELECT order_status, COUNT(*) as count FROM orders WHERE vehicle_id IN " +
            "(SELECT vehicle_id FROM vehicles WHERE owner_id = #{ownerId}) " +
            "GROUP BY order_status")
    List<Map<String, Object>> countOrdersByStatus(@Param("ownerId") Integer ownerId);

    // 获取系统所有订单
    List<Order> findAllOrders();

    // 按条件搜索订单
    List<Order> searchOrders(@Param("params") Map<String, String> params);

    int deleteById(@Param("orderId") Integer orderId);

    // 分页查询
    List<Order> searchOrders(@Param("params") Map<String,String> params,
                             @Param("offset") int offset,
                             @Param("limit") int limit);
    // 总条数
    int countOrders(@Param("params") Map<String,String> params);

}