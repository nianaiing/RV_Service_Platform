package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.ChatSession;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ChatSessionMapper {

    @Insert("INSERT INTO chat_sessions (vehicle_id, tenant_id, owner_id, session_type, status) " +
            "VALUES (#{vehicleId}, #{tenantId}, #{ownerId}, #{sessionType}, 'active')")
    @Options(useGeneratedKeys = true, keyProperty = "sessionId")
    boolean createChatSession(ChatSession session);

    @Select("SELECT * FROM chat_sessions WHERE vehicle_id = #{vehicleId} AND tenant_id = #{tenantId} AND session_type = 'pre_order'")
    @Results({
            @Result(property = "sessionId", column = "session_id"),
            @Result(property = "vehicleId", column = "vehicle_id"),
            @Result(property = "tenantId", column = "tenant_id"),
            @Result(property = "ownerId", column = "owner_id"),
            @Result(property = "orderId", column = "order_id"),
            @Result(property = "sessionType", column = "session_type"),
            @Result(property = "status", column = "status"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    ChatSession findPreOrderSession(@Param("vehicleId") Integer vehicleId, @Param("tenantId") Integer tenantId);

    @Select("SELECT cs.*, CONCAT(v.brand, ' ', v.model) as vehicleInfo, u.real_name as ownerName " +
            "FROM chat_sessions cs " +
            "JOIN vehicles v ON cs.vehicle_id = v.vehicle_id " +
            "JOIN users u ON cs.owner_id = u.user_id " +
            "WHERE cs.tenant_id = #{tenantId} " +
            "ORDER BY cs.updated_at DESC")
    List<ChatSession> getTenantSessions(Integer tenantId);

    @Select("SELECT cs.*, CONCAT(v.brand, ' ', v.model) as vehicleInfo, u.real_name as tenantName " +
            "FROM chat_sessions cs " +
            "JOIN vehicles v ON cs.vehicle_id = v.vehicle_id " +
            "JOIN users u ON cs.tenant_id = u.user_id " +
            "WHERE cs.owner_id = #{ownerId} AND cs.status = 'active' " +
            "ORDER BY cs.updated_at DESC")
    List<ChatSession> getOwnerSessions(Integer ownerId);

    @Select("SELECT * FROM chat_sessions WHERE session_id = #{sessionId}")
    ChatSession findById(Integer sessionId);

    @Update("UPDATE chat_sessions SET status = 'closed' WHERE session_id = #{sessionId}")
    boolean closeSession(Integer sessionId);

    @Update("UPDATE chat_sessions SET updated_at = NOW() WHERE session_id = #{sessionId}")
    boolean updateSessionTime(@Param("sessionId") Integer sessionId);

    // 查询所有会话（包含冗余字段）
    @Select("SELECT cs.*, CONCAT(v.brand, ' ', v.model) as vehicleInfo, " +
            "u_tenant.real_name as tenantName, u_owner.real_name as ownerName " +
            "FROM chat_sessions cs " +
            "JOIN vehicles v ON cs.vehicle_id = v.vehicle_id " +
            "JOIN users u_tenant ON cs.tenant_id = u_tenant.user_id " +
            "JOIN users u_owner ON cs.owner_id = u_owner.user_id " +
            "ORDER BY cs.updated_at DESC")
    List<ChatSession> getAllSessions();

    @Delete("DELETE FROM chat_sessions WHERE session_id = #{sessionId}")
    boolean deleteSession(Integer sessionId);

    @Delete("DELETE FROM chat_sessions WHERE vehicle_id = #{vehicleId}")
    int deleteByVehicleId(@Param("vehicleId") Integer vehicleId);


}