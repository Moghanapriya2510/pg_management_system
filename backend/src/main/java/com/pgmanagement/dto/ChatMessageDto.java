package com.pgmanagement.dto;

import com.pgmanagement.entity.DirectMessage;

import java.time.LocalDateTime;

/** WebSocket payload mirroring the frontend DirectMessage model. */
public record ChatMessageDto(Long id, UserBriefDto sender, UserBriefDto recipient,
                             String body, Boolean isRead, LocalDateTime createdAt) {
    public static ChatMessageDto from(DirectMessage m) {
        return new ChatMessageDto(
                m.getId(),
                UserBriefDto.from(m.getSender()),
                UserBriefDto.from(m.getRecipient()),
                m.getBody(),
                m.getIsRead(),
                m.getCreatedAt());
    }
}
