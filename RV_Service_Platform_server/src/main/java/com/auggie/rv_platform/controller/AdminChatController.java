package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.ChatSession;
import com.auggie.rv_platform.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/chat")
public class AdminChatController {

    @Autowired
    private ChatSessionService chatSessionService;

    // 获取所有聊天会话（管理员权限）
    @GetMapping("/sessions/all")
    public Map<String, Object> getAllSessions() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ChatSession> sessions = chatSessionService.getAllSessions();
            result.put("success", true);
            result.put("data", sessions);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 删除聊天会话及所有关联消息（管理员权限）
    @DeleteMapping("/session/{sessionId}")
    public Map<String, Object> deleteSession(@PathVariable Integer sessionId,
                                             @RequestParam Integer adminId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = chatSessionService.deleteSession(sessionId);
            if (success) {
                result.put("success", true);
                result.put("message", "会话及消息已删除");
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}
