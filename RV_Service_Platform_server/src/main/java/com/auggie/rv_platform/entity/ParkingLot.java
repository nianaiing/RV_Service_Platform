package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Alias("ParkingLot")
public class ParkingLot {
    private Integer parkingId;
    private Integer userId;
    private String name;
    private String address;
    private String description;
    private String facilities;
    private String openingHours;
    private String feeInfo;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String uploadUserName;
    private String primaryImage;
}
