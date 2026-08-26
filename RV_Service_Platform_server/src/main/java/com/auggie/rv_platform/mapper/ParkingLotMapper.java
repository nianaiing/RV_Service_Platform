package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.ParkingLot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@Mapper
public interface ParkingLotMapper {
    boolean insertParkingLot(@Param("parking") ParkingLot parkingLot);

    boolean updateById(@Param("parking") ParkingLot parkingLot);

    boolean deleteById(@Param("parkingId") Integer parkingId);

    ParkingLot findById(@Param("parkingId") Integer parkingId);

    List<ParkingLot> findAll(@Param("status") String status);

    List<ParkingLot> findByUserId(@Param("userId") Integer userId);

    List<ParkingLot> searchParkings(@Param("params") Map<String, String> params);

    boolean updateStatus(@Param("parkingId") Integer parkingId, @Param("status") String status);

    List<Map<String,Object>> findPendingParking();
}
