package com.auggie.rv_platform.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Message {
    private Integer messageId;
    private Integer orderId;
    private Integer sessionId;
    private Integer senderId;
    private Integer receiverId;
    private String content;
    private String messageType;
    private LocalDateTime createdAt;
    private Boolean isRead;
    private String senderName;
}
