package com.auggie.rv_platform.service;

import com.auggie.rv_platform.entity.ChatSession;
import com.auggie.rv_platform.entity.Vehicle;
import com.auggie.rv_platform.mapper.ChatSessionMapper;
import com.auggie.rv_platform.mapper.VehicleMapper;
import com.auggie.rv_platform.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatSessionService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private VehicleMapper vehicleMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Transactional
    public ChatSession getOrCreatePreOrderSession(Integer vehicleId, Integer tenantId) {
        ChatSession existing = chatSessionMapper.findPreOrderSession(vehicleId, tenantId);
        if (existing != null) {
            return existing;
        }

        Vehicle vehicle = vehicleMapper.findById(vehicleId);
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }

        System.out.println("Creating session - Vehicle ownerId: " + vehicle.getOwnerId());

        ChatSession session = new ChatSession();
        session.setVehicleId(vehicleId);
        session.setTenantId(tenantId);
        session.setOwnerId(vehicle.getOwnerId());
        session.setSessionType("pre_order");

        chatSessionMapper.createChatSession(session);
        return session;
    }

    public List<ChatSession> getTenantSessions(Integer tenantId) {
        return chatSessionMapper.getTenantSessions(tenantId);
    }

    public List<ChatSession> getOwnerSessions(Integer ownerId) {
        return chatSessionMapper.getOwnerSessions(ownerId);
    }

    public ChatSession findById(Integer sessionId) {
        return chatSessionMapper.findById(sessionId);
    }

    @Transactional
    public boolean closeSession(Integer sessionId) {
        return chatSessionMapper.closeSession(sessionId);
    }

    // 获取所有会话（管理员）
    public List<ChatSession> getAllSessions() {
        return chatSessionMapper.getAllSessions();
    }

    // 删除会话及关联消息（管理员）
    @Transactional
    public boolean deleteSession(Integer sessionId) {
        messageMapper.deleteBySessionId(sessionId);
        return chatSessionMapper.deleteSession(sessionId);
    }
}
