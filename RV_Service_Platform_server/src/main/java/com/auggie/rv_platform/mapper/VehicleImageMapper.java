package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.VehicleImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface VehicleImageMapper {
    // 根据车辆ID查询所有图片
    List<VehicleImage> findByVehicleId(@Param("vehicleId") Integer vehicleId);

    // 插入图片记录
    boolean insert(@Param("image") VehicleImage image);

    // 设置主图
    boolean setPrimary(@Param("imageId") Integer imageId, @Param("vehicleId") Integer vehicleId);

    // 取消所有主图标记
    boolean clearPrimary(@Param("vehicleId") Integer vehicleId);

    // 删除图片
    boolean deleteById(@Param("imageId") Integer imageId);

    // 获取主图
    VehicleImage findPrimary(@Param("vehicleId") Integer vehicleId);

    boolean deleteByVehicleId(@Param("vehicleId") Integer vehicleId);
}