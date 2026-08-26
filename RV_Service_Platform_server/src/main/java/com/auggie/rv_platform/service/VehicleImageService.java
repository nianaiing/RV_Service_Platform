package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.VehicleImage;
import com.auggie.rv_platform.mapper.VehicleImageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class VehicleImageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.access-url}")
    private String accessUrl;

    @Autowired
    private VehicleImageMapper imageMapper;

    public VehicleImage uploadImage(Integer vehicleId, MultipartFile file, boolean isPrimary) throws IOException {
        System.out.println("[Service] 开始上传图片 - vehicleId: " + vehicleId + ", isPrimary: " + isPrimary);

        String targetDirPath = uploadDir + File.separator + "vehicles" + File.separator + vehicleId;
        File dir = new File(targetDirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;
        System.out.println("[Service] 原始文件名: " + originalFilename + ", 新文件名: " + newFilename);

        File dest = new File(dir, newFilename);
        file.transferTo(dest);
        System.out.println("[Service] 文件保存到: " + dest.getAbsolutePath());

        String imageUrl = accessUrl + "/vehicles/" + vehicleId + "/" + newFilename;
        System.out.println("[Service] 访问URL: " + imageUrl);

        if (isPrimary) {
            imageMapper.clearPrimary(vehicleId);
        }

        VehicleImage image = new VehicleImage();
        image.setVehicleId(vehicleId);
        image.setImageUrl(imageUrl);
        image.setIsPrimary(isPrimary);

        imageMapper.insert(image);
        System.out.println("[Service] 图片记录保存到数据库 - imageId: " + image.getImageId());

        return image;
    }

    public List<VehicleImage> getVehicleImages(Integer vehicleId) {
        System.out.println("[Service] 查询车辆图片 - vehicleId: " + vehicleId);
        List<VehicleImage> images = imageMapper.findByVehicleId(vehicleId);
        System.out.println("[Service] 查询到 " + images.size() + " 张图片");
        for (VehicleImage img : images) {
            System.out.println("[Service] 图片信息 - imageId: " + img.getImageId() + ", URL: " + img.getImageUrl());
        }
        return images;
    }

    public boolean setPrimaryImage(Integer imageId, Integer vehicleId) {
        System.out.println("[Service] 设置主图 - imageId: " + imageId + ", vehicleId: " + vehicleId);
        imageMapper.clearPrimary(vehicleId);
        boolean result = imageMapper.setPrimary(imageId, vehicleId);
        System.out.println("[Service] 设置主图结果: " + result);
        return result;
    }

    public boolean deleteImage(Integer imageId) {
        System.out.println("[Service] 删除图片 - imageId: " + imageId);
        boolean result = imageMapper.deleteById(imageId);
        System.out.println("[Service] 删除结果: " + result);
        return result;
    }
}