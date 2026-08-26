package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.ParkingReview;
import com.auggie.rv_platform.mapper.ParkingReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ParkingReviewService {

    @Autowired
    private ParkingReviewMapper parkingReviewMapper;

    // 添加评价
    public boolean addReview(ParkingReview review) {
        return parkingReviewMapper.insertReview(review);
    }

    // 获取停车场评价列表
    public List<ParkingReview> getParkingReviews(Integer parkingId) {
        return parkingReviewMapper.findByParkingId(parkingId);
    }

    // 获取用户自己的评价
    public List<ParkingReview> getUserReviews(Integer userId) {
        return parkingReviewMapper.findByUserId(userId);
    }

    // 获取停车场平均评分
    public Double getAverageRating(Integer parkingId) {
        Double avg = parkingReviewMapper.getAverageRating(parkingId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }
}
