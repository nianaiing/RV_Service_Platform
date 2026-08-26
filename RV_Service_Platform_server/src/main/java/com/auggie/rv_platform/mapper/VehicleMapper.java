package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
@Mapper
public interface VehicleMapper {
    List<Vehicle> findBySearch(@Param("ownerId") Integer ownerId,
                               @Param("brand") String brand,
                               @Param("licensePlate") String licensePlate,
                               @Param("status") String status);

    Vehicle findById(@Param("vehicleId") Integer vehicleId);

    int insertVehicle(@Param("vehicle") Vehicle vehicle);

    int updateById(@Param("vehicle") Vehicle vehicle);

    int deleteById(@Param("vehicleId") Integer vehicleId);

    @Select("SELECT COUNT(*) FROM vehicles WHERE owner_id = #{ownerId}")
    Integer countByOwnerId(@Param("ownerId") Integer ownerId);

    @Select("SELECT COUNT(*) FROM vehicles")
    Integer countAllVehicles();

    List<Map<String, Object>> findByStatus(@Param("status") String status);

    @Select("SELECT * FROM vehicles WHERE status = 'pending' ORDER BY created_at DESC")
    List<Vehicle> findPendingVehicles();

    List<Map<String, Object>> findPendingVehicle();

    List<Vehicle> findRentableBySearch(@Param("vehicleType") String vehicleType,
                                       @Param("brand") String brand,
                                       @Param("fuelType") String fuelType,
                                       @Param("minPrice") BigDecimal minPrice,
                                       @Param("maxPrice") BigDecimal maxPrice);

    List<Vehicle> findBySearchWithOwner(@Param("status") String status, @Param("ownerInfo") String ownerInfo);

    @Select("SELECT COUNT(*) FROM vehicles WHERE license_plate = #{licensePlate}")
    int countByLicensePlate(@Param("licensePlate") String licensePlate);
}