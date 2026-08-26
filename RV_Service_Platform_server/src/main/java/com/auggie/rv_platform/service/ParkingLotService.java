package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.ParkingImage;
import com.auggie.rv_platform.entity.ParkingLot;
import com.auggie.rv_platform.mapper.ParkingImageMapper;
import com.auggie.rv_platform.mapper.ParkingLotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class ParkingLotService {

    @Autowired
    private ParkingLotMapper parkingLotMapper;

    @Autowired
    private ParkingImageMapper parkingImageMapper;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.access-url}")
    private String accessUrl;

    // 管理员获取停车场列表
    public List<ParkingLot> getParkingList(String status) {
        return parkingLotMapper.findAll(status);
    }

    // 获取停车场详情
    public ParkingLot getParkingDetail(Integer parkingId) {
        return parkingLotMapper.findById(parkingId);
    }

    // 搜索停车场（已审核通过的）
    public List<ParkingLot> searchParkings(String name, String address, String facilities) {
        java.util.Map<String, String> params = new java.util.HashMap<>();
        if (name != null && !name.isEmpty()) params.put("name", name);
        if (address != null && !address.isEmpty()) params.put("address", address);
        if (facilities != null && !facilities.isEmpty()) params.put("facilities", facilities);
        params.put("status", "approved");
        return parkingLotMapper.searchParkings(params);
    }

    // 获取用户自己上传的停车场
    public List<ParkingLot> getUserParkings(Integer userId) {
        return parkingLotMapper.findByUserId(userId);
    }

    // 上传停车场信息
    @Transactional
    public boolean uploadParkingLot(ParkingLot parkingLot) {
        parkingLot.setStatus("pending");
        return parkingLotMapper.insertParkingLot(parkingLot);
    }

    // 管理员审核停车场
    public boolean reviewParkingLot(Integer parkingId, String status) {
        return parkingLotMapper.updateStatus(parkingId, status);
    }

    // 管理员编辑停车场信息
    public boolean updateParkingLot(ParkingLot parkingLot) {
        return parkingLotMapper.updateById(parkingLot);
    }

    // 管理员删除停车场（级联删除图片）
    @Transactional
    public boolean deleteParkingLot(Integer parkingId) {
        try {
            parkingImageMapper.deleteByParkingId(parkingId);
            return parkingLotMapper.deleteById(parkingId);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 上传停车场图片
    public ParkingImage uploadImage(Integer parkingId, MultipartFile file) throws IOException {
        String targetDirPath = uploadDir + File.separator + "parkings" + File.separator + parkingId;
        File dir = new File(targetDirPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                throw new IOException("无法创建上传目录: " + targetDirPath);
            }
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IOException("文件名无效");
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;

        File dest = new File(dir, newFilename);
        file.transferTo(dest);

        String imageUrl = accessUrl + "/parkings/" + parkingId + "/" + newFilename;

        ParkingImage image = new ParkingImage();
        image.setParkingId(parkingId);
        image.setImageUrl(imageUrl);
        parkingImageMapper.insert(image);

        return image;
    }

    // 获取停车场图片
    public List<ParkingImage> getParkingImages(Integer parkingId) {
        return parkingImageMapper.findByParkingId(parkingId);
    }

    // 删除单张图片
    public boolean deleteImage(Integer imageId) {
        return parkingImageMapper.deleteById(imageId);
    }
}