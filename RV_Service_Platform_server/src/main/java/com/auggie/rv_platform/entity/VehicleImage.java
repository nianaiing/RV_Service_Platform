package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Alias("VehicleImage")
public class VehicleImage {
    private Integer imageId;
    private Integer vehicleId;
    private String imageUrl;
    private Boolean isPrimary;
    private Timestamp uploadTime;
}