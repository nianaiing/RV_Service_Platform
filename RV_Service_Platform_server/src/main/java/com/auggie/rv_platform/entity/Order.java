package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Alias("Order")
public class Order {
    private Integer orderId;
    private String orderNumber;
    private Integer tenantId;
    private Integer vehicleId;
    private String startDate;
    private String endDate;
    private Integer totalDays;
    private BigDecimal totalAmount;
    private String orderStatus;
    private String pickupLocation;
    private String createdAt;
    private Integer ownerId;
    private String brand;
    private String model;
    private BigDecimal dailyPrice;
    private String ownerName;
    private String tenantName;
    private String tenantPhone;
}