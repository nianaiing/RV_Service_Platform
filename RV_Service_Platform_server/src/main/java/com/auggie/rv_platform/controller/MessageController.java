package com.auggie.rv_platform.controller;

import com.auggie.rv_platform.entity.Message;
import com.auggie.rv_platform.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/session/list")
    public Map<String, Object> getMessagesBySessionId(@RequestParam Integer sessionId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Message> messages = messageService.getMessagesBySessionId(sessionId);
            result.put("success", true);
            result.put("data", messages);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/session/send")
    public Map<String, Object> sendMessageBySession(@RequestBody Message message) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = messageService.sendMessageBySession(message);
            result.put("success", success);
            result.put("message", success ? "发送成功" : "发送失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/unread-count")
    public Map<String, Object> getUnreadCount(@RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = messageService.getUnreadCount(userId);
            result.put("success", true);
            result.put("data", Map.of("count", count));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/mark-read")
    public Map<String, Object> markMessagesAsRead(@RequestParam Integer sessionId,
                                                  @RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            messageService.markMessagesAsRead(sessionId, userId);
            result.put("success", true);
            result.put("message", "已标记为已读");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/recent-unread")
    public Map<String, Object> getRecentUnreadMessages(@RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Message> messages = messageService.getRecentUnreadMessages(userId);
            result.put("success", true);
            result.put("data", messages);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}