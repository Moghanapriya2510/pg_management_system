package com.pgmanagement.dto;

import com.pgmanagement.entity.Notification;

import java.time.LocalDateTime;

/** WebSocket payload mirroring the frontend Notification model. */
public record NotificationDto(Long id, String message, String type, Boolean isRead, LocalDateTime createdAt) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(n.getId(), n.getMessage(), n.getType(), n.getIsRead(), n.getCreatedAt());
    }
}
