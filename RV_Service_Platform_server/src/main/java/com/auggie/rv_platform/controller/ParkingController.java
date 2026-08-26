package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.ParkingLot;
import com.auggie.rv_platform.entity.ParkingImage;
import com.auggie.rv_platform.service.ParkingLotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parkings")
public class ParkingController {

    @Autowired
    private ParkingLotService parkingLotService;

    @PostMapping("/upload")
    public Map<String, Object> uploadParking(@RequestBody ParkingLot parkingLot) {
        Map<String, Object> result = new HashMap<>();
        try {
            Integer userId = parkingLot.getUserId();
            if (userId == null || userId <= 0) {
                result.put("success", false);
                result.put("message", "请先登录");
                return result;
            }
            parkingLot.setStatus("pending");
            boolean success = parkingLotService.uploadParkingLot(parkingLot);
            result.put("success", success);
            result.put("parkingId", parkingLot.getParkingId());
            result.put("message", success ? "提交成功，等待管理员审核" : "提交失败");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "提交失败: " + e.getMessage());
        }
        return result;
    }

    // 上传图片
    @PostMapping("/images/upload")
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file,
                                           @RequestParam("parkingId") Integer parkingId) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (file == null || file.isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择文件");
                return result;
            }

            ParkingImage image = parkingLotService.uploadImage(parkingId, file);
            result.put("success", true);
            result.put("data", image);
        } catch (IOException e) {
            result.put("success", false);
            result.put("message", "上传失败: " + e.getMessage());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "上传异常: " + e.getMessage());
        }
        return result;
    }

    // 获取停车场列表（已审核通过的）
    @GetMapping("/list")
    public Map<String, Object> getParkingList(@RequestParam(required = false) String name,
                                              @RequestParam(required = false) String address,
                                              @RequestParam(required = false) String facilities) {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("搜索停车场 - 名称: " + name + ", 地址: " + address + ", 设施: " + facilities);
            List<ParkingLot> list = parkingLotService.searchParkings(name, address, facilities);
            result.put("success", true);
            result.put("data", list);
            System.out.println("返回停车场数量: " + list.size());
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    // 获取停车场详情
    @GetMapping("/detail/{parkingId}")
    public Map<String, Object> getParkingDetail(@PathVariable Integer parkingId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ParkingLot parking = parkingLotService.getParkingDetail(parkingId);
            List<ParkingImage> images = parkingLotService.getParkingImages(parkingId);

            result.put("success", true);
            result.put("parking", parking);
            result.put("images", images);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    // 获取用户自己上传的停车场
    @GetMapping("/my-uploads")
    public Map<String, Object> getMyUploads(@RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ParkingLot> list = parkingLotService.getUserParkings(userId);
            result.put("success", true);
            result.put("data", list);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }
}