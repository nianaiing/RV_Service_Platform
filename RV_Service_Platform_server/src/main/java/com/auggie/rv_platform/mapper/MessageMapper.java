package com.auggie.rv_platform.mapper;

import com.auggie.rv_platform.entity.Message;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface MessageMapper {

    @Select("SELECT COUNT(*) FROM messages " +
            "WHERE receiver_id = #{userId} AND is_read = FALSE AND session_id IS NOT NULL")
    int getUnreadCount(@Param("userId") Integer userId);

    @Select("SELECT m.*, u.username as senderName " +
            "FROM messages m " +
            "JOIN users u ON m.sender_id = u.user_id " +
            "WHERE m.session_id = #{sessionId} " +
            "ORDER BY m.created_at ASC")
    @Results({
            @Result(property = "messageId", column = "message_id"),
            @Result(property = "sessionId", column = "session_id"),
            @Result(property = "senderId", column = "sender_id"),
            @Result(property = "receiverId", column = "receiver_id"),
            @Result(property = "messageType", column = "message_type"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "senderName", column = "sender_name")
    })
    List<Message> getMessagesBySessionId(Integer sessionId);

    @Insert("INSERT INTO messages (session_id, sender_id, receiver_id, content, message_type, created_at) " +
            "VALUES (#{sessionId}, #{senderId}, #{receiverId}, #{content}, #{messageType}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "messageId")
    int insertSessionMessage(Message message);

    @Update("UPDATE messages SET is_read = TRUE " +
            "WHERE session_id = #{sessionId} AND receiver_id = #{userId}")
    void markSessionMessagesAsRead(@Param("sessionId") Integer sessionId, @Param("userId") Integer userId);

    @Select("SELECT m.*, u.username as senderName, CONCAT(v.brand, ' ', v.model) as vehicleInfo " +
            "FROM messages m " +
            "JOIN users u ON m.sender_id = u.user_id " +
            "JOIN chat_sessions cs ON m.session_id = cs.session_id " +
            "JOIN vehicles v ON cs.vehicle_id = v.vehicle_id " +
            "WHERE m.receiver_id = #{userId} AND m.is_read = FALSE " +
            "GROUP BY m.session_id " +
            "ORDER BY m.created_at DESC " +
            "LIMIT 50")
    List<Message> getRecentUnreadMessages(Integer userId);

    // 删除会话下的所有消息
    @Delete("DELETE FROM messages WHERE session_id = #{sessionId}")
    void deleteBySessionId(Integer sessionId);

    @Delete("DELETE m FROM messages m " +
            "JOIN chat_sessions cs ON m.session_id = cs.session_id " +
            "WHERE cs.vehicle_id = #{vehicleId}")
    int deleteByVehicleId(@Param("vehicleId") Integer vehicleId);

    @Update("UPDATE messages SET is_read = FALSE WHERE receiver_id = #{receiverId} AND session_id = #{sessionId}")
    void incrementUnreadCount(@Param("receiverId") Integer receiverId, @Param("sessionId") Integer sessionId);
}