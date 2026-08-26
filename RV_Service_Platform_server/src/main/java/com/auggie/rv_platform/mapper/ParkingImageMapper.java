package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.ParkingImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface ParkingImageMapper {
    boolean insert(@Param("image") ParkingImage image);

    boolean deleteByParkingId(@Param("parkingId") Integer parkingId);

    boolean deleteById(@Param("imageId") Integer imageId);

    List<ParkingImage> findByParkingId(@Param("parkingId") Integer parkingId);
}
