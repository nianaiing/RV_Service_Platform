package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.VehicleImage;
import com.auggie.rv_platform.service.VehicleImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner/vehicles/images")
public class VehicleImageController {

    @Autowired
    private VehicleImageService imageService;

    // 上传图片
    @PostMapping("/upload")
    public Map<String, Object> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("vehicleId") Integer vehicleId,
            HttpServletRequest request) {

        Map<String, Object> result = new HashMap<>();

        System.out.println("[上传接口] 接收到请求 - vehicleId: " + vehicleId);
        System.out.println("[上传接口] 文件信息 - 名称: " + file.getOriginalFilename() +
                ", 大小: " + file.getSize() + " bytes, 类型: " + file.getContentType());

        if (file == null || file.isEmpty()) {
            System.err.println("[上传接口] 文件为空");
            result.put("success", false);
            result.put("message", "请选择要上传的文件");
            return result;
        }

        if (vehicleId == null || vehicleId <= 0) {
            System.err.println("[上传接口] vehicleId 无效: " + vehicleId);
            result.put("success", false);
            result.put("message", "车辆ID无效");
            return result;
        }

        try {
            VehicleImage image = imageService.uploadImage(vehicleId, file, false);

            System.out.println("[上传接口] 上传成功 - imageId: " + image.getImageId() +
                    ", URL: " + image.getImageUrl());

            result.put("success", true);
            result.put("message", "上传成功");
            result.put("data", image);

        } catch (IOException e) {
            System.err.println("[上传接口] IO 异常: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "上传失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("[上传接口] 其他异常: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "上传异常: " + e.getMessage());
        }

        System.out.println("[上传接口] 返回结果: " + result);
        return result;
    }

    @GetMapping("/list")
    public Map<String, Object> getImages(@RequestParam Integer vehicleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("[查询接口] 查询车辆图片 - vehicleId: " + vehicleId);

            List<VehicleImage> images = imageService.getVehicleImages(vehicleId);

            System.out.println("[查询接口] 查询成功 - 找到 " + images.size() + " 张图片");

            result.put("success", true);
            result.put("data", images);
        } catch (Exception e) {
            System.err.println("[查询接口] 查询异常: " + e.getMessage());
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/set-primary")
    public Map<String, Object> setPrimary(@RequestBody Map<String, Integer> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer imageId = params.get("imageId");
            Integer vehicleId = params.get("vehicleId");

            System.out.println("[主图接口] 设置主图 - imageId: " + imageId + ", vehicleId: " + vehicleId);

            boolean success = imageService.setPrimaryImage(imageId, vehicleId);

            result.put("success", success);
            result.put("message", success ? "设置主图成功" : "设置主图失败");
        } catch (Exception e) {
            System.err.println("[主图接口] 异常: " + e.getMessage());
            result.put("success", false);
            result.put("message", "操作失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{imageId}")
    public Map<String, Object> deleteImage(@PathVariable Integer imageId) {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("🗑️ [删除接口] 删除图片 - imageId: " + imageId);

            boolean success = imageService.deleteImage(imageId);

            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            System.err.println("[删除接口] 异常: " + e.getMessage());
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}