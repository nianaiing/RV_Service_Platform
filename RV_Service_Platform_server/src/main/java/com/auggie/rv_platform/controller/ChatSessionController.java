package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.ChatSession;
import com.auggie.rv_platform.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatSessionController {

    @Autowired
    private ChatSessionService chatSessionService;

    // 初始化预订单聊天会话
    @PostMapping("/pre-order/init")
    public Map<String, Object> initPreOrderChat(@RequestParam Integer vehicleId,
                                                @RequestParam Integer tenantId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ChatSession session = chatSessionService.getOrCreatePreOrderSession(vehicleId, tenantId);
            result.put("success", true);
            result.put("data", session);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 获取租户的聊天会话列表
    @GetMapping("/sessions/tenant")
    public Map<String, Object> getTenantSessions(@RequestParam Integer tenantId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ChatSession> sessions = chatSessionService.getTenantSessions(tenantId);
            result.put("success", true);
            result.put("data", sessions);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 获取车主的聊天会话列表
    @GetMapping("/sessions/owner")
    public Map<String, Object> getOwnerSessions(@RequestParam Integer ownerId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ChatSession> sessions = chatSessionService.getOwnerSessions(ownerId);
            result.put("success", true);
            result.put("data", sessions);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 根据ID查询会话详情
    @GetMapping("/session/{sessionId}")
    public Map<String, Object> getSessionById(@PathVariable Integer sessionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ChatSession session = chatSessionService.findById(sessionId);
            result.put("success", true);
            result.put("data", session);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // 关闭聊天会话
    @PostMapping("/session/close/{sessionId}")
    public Map<String, Object> closeSession(@PathVariable Integer sessionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = chatSessionService.closeSession(sessionId);
            result.put("success", success);
            result.put("message", success ? "会话已关闭" : "关闭失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}