package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.User;
import com.auggie.rv_platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData) {
        System.out.println("正在验证用户登录: " + loginData);
        Map<String, Object> result = new HashMap<>();

        String username = loginData.get("username");
        String password = loginData.get("password");
        String role = loginData.get("role");

        if (username == null || password == null || role == null) {
            result.put("success", false);
            result.put("message", "参数不完整");
            return result;
        }

        User user = userService.login(username, password, role);
        if (user == null) {
            result.put("success", false);
            result.put("message", "账号或密码错误");
            return result;
        }

        if (!"active".equals(user.getStatus())) {
            result.put("success", false);
            result.put("message", "账号状态异常");
            return result;
        }

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("user", user);

        return result;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        System.out.println("正在注册用户: " + user);
        Map<String, Object> result = new HashMap<>();

        if (user.getUsername() == null || user.getUsername().length() < 3) {
            result.put("success", false);
            result.put("message", "用户名至少3位");
            return result;
        }

        if (user.getPassword() == null || user.getPassword().length() < 6) {
            result.put("success", false);
            result.put("message", "密码至少6位");
            return result;
        }

        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            result.put("success", false);
            result.put("message", "邮箱格式错误");
            return result;
        }

        boolean success = userService.register(user);
        if (success) {
            result.put("success", true);
            result.put("message", "注册成功");
        } else {
            result.put("success", false);
            result.put("message", "用户名已存在");
        }
        return result;
    }
}