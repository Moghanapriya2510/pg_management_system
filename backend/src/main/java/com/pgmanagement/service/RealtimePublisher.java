package com.pgmanagement.service;

import com.pgmanagement.dto.BadgeCounts;
import com.pgmanagement.dto.ChatMessageDto;
import com.pgmanagement.dto.NotificationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Thin wrapper over {@link SimpMessagingTemplate} for pushing live updates to a
 * specific user's STOMP session. All sends are best-effort — a delivery failure
 * (e.g. the user isn't currently connected) must never break the originating
 * business transaction, so every call swallows exceptions.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RealtimePublisher {

    private final SimpMessagingTemplate template;

    public void notifyUser(String email, NotificationDto dto) {
        send(email, "/queue/notifications", dto);
    }

    public void chatTo(String email, ChatMessageDto dto) {
        send(email, "/queue/messages", dto);
    }

    public void badge(String email, BadgeCounts counts) {
        send(email, "/queue/badges", counts);
    }

    private void send(String email, String destination, Object payload) {
        if (email == null) return;
        try {
            template.convertAndSendToUser(email, destination, payload);
        } catch (Exception e) {
            log.debug("Realtime push to {}{} failed: {}", email, destination, e.getMessage());
        }
    }
}
