package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Alias("Vehicle")
public class Vehicle {
    private Integer vehicleId;
    private Integer ownerId;
    private String brand;
    private String model;
    private String vehicleType;
    private Integer year;
    private String licensePlate;
    private String vehicleSize;
    private String fuelType;
    private String transmission;
    private BigDecimal dailyPrice;
    private String description;
    private String features;
    private String address;
    private String status;
    private String createdAt;
    private String updatedAt;
    private String ownerName;
    private String ownerPhone;
    private String tenantName;
    private String tenantPhone;
    private String currentOrderStatus;
}