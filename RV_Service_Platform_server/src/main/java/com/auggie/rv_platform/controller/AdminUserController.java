// AdminUserController.java
package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.User;
import com.auggie.rv_platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    // 获取用户列表（按角色）
    @GetMapping("/list")
    public Map<String, Object> getUserListByRole(@RequestParam String role) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = userService.getUsersByRole(role);
            result.put("success", true);
            result.put("data", users);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户列表失败: " + e.getMessage());
        }
        return result;
    }

    // 删除用户
    @DeleteMapping("/{userId}")
    public Map<String, Object> deleteUser(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userService.deleteUserById(userId);
            result.put("success", success);
            result.put("message", success ? "用户删除成功" : "用户删除失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}