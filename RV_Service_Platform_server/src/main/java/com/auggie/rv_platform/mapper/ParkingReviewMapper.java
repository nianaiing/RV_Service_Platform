package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.ParkingReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface ParkingReviewMapper {
    boolean insertReview(@Param("review") ParkingReview review);

    List<ParkingReview> findByParkingId(@Param("parkingId") Integer parkingId);

    List<ParkingReview> findByUserId(@Param("userId") Integer userId);

    Double getAverageRating(@Param("parkingId") Integer parkingId);
}
