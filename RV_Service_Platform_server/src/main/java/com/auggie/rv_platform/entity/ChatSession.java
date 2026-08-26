package com.auggie.rv_platform.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChatSession {
    private Integer sessionId;
    private Integer vehicleId;
    private Integer tenantId;
    private Integer ownerId;
    private Integer orderId;
    private String sessionType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String vehicleInfo;
    private String ownerName;
    private String tenantName;
}
