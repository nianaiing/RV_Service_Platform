package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Alias("ParkingImage")
public class ParkingImage {
    private Integer imageId;
    private Integer parkingId;
    private String imageUrl;
    private Timestamp uploadTime;
}
