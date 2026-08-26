package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.ParkingReview;
import com.auggie.rv_platform.service.ParkingReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parkings/reviews")
public class ParkingReviewController {

    @Autowired
    private ParkingReviewService parkingReviewService;

    // 添加评价
    @PostMapping("/add")
    public Map<String, Object> addReview(@RequestBody ParkingReview review) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (review.getUserId() == null || review.getUserId() <= 0) {
                result.put("success", false);
                result.put("message", "请先登录");
                return result;
            }

            boolean success = parkingReviewService.addReview(review);
            result.put("success", success);
            result.put("message", success ? "评价成功" : "评价失败");
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "评价失败: " + e.getMessage());
        }
        return result;
    }

    // 获取停车场评价列表
    @GetMapping("/list/{parkingId}")
    public Map<String, Object> getReviews(@PathVariable Integer parkingId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ParkingReview> list = parkingReviewService.getParkingReviews(parkingId);
            Double avgRating = parkingReviewService.getAverageRating(parkingId);

            result.put("success", true);
            result.put("data", list);
            result.put("averageRating", avgRating);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }
}
