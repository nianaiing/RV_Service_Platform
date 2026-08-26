package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.User;
import com.auggie.rv_platform.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public User login(String username, String password, String role) {
        User user = userMapper.findByUsernameAndRole(username, role);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean register(User user) {
        User existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            return false;
        }

        if (user.getStatus() == null) {
            user.setStatus("active");
        }

        int rows = userMapper.insertUser(user);
        return rows > 0;
    }

    public List<User> getUsersByRole(String role) {
        return userMapper.findByRole(role);
    }

    public boolean deleteUserById(Integer userId) {
        try {
            int affectedRows = userMapper.deleteById(userId);
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}