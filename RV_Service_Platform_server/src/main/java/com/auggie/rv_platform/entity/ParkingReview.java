package com.auggie.rv_platform.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Alias("ParkingReview")
public class ParkingReview {
    private Integer reviewId;
    private Integer parkingId;
    private Integer userId;
    private Integer rating;
    private String comment;
    private String experience;
    private String visitDate;
    private Timestamp createdAt;
    private String reviewerName;
}
