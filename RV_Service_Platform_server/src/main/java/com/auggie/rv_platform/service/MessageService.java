package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.ChatSession;
import com.auggie.rv_platform.entity.Message;
import com.auggie.rv_platform.mapper.ChatSessionMapper;
import com.auggie.rv_platform.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    public List<Message> getMessagesBySessionId(Integer sessionId) {
        return messageMapper.getMessagesBySessionId(sessionId);
    }

    @Transactional
    public boolean sendMessageBySession(Message message) {
        if (message.getSessionId() == null) {
            throw new RuntimeException("会话ID不能为空");
        }

        ChatSession session = chatSessionMapper.findById(message.getSessionId());
        if (session == null) {
            throw new RuntimeException("会话不存在");
        }

        if (!message.getSenderId().equals(session.getTenantId()) &&
                !message.getSenderId().equals(session.getOwnerId())) {
            throw new RuntimeException("无权在此会话中发送消息");
        }

        if (message.getSenderId().equals(session.getTenantId())) {
            message.setReceiverId(session.getOwnerId());
        } else {
            message.setReceiverId(session.getTenantId());
        }

        message.setMessageType("text");

        // 插入消息
        int rows = messageMapper.insertSessionMessage(message);
        if (rows <= 0) {
            throw new RuntimeException("消息发送失败");
        }

        // 更新会话时间
        chatSessionMapper.updateSessionTime(message.getSessionId());

        return true;
    }

    public int getUnreadCount(Integer userId) {
        return messageMapper.getUnreadCount(userId);
    }

    @Transactional
    public void markMessagesAsRead(Integer sessionId, Integer userId) {
        messageMapper.markSessionMessagesAsRead(sessionId, userId);
    }

    public List<Message> getRecentUnreadMessages(Integer userId) {
        return messageMapper.getRecentUnreadMessages(userId);
    }
}