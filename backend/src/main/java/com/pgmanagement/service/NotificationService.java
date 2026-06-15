package com.pgmanagement.service;

import com.pgmanagement.dto.BadgeCounts;
import com.pgmanagement.dto.NotificationDto;
import com.pgmanagement.entity.Notification;
import com.pgmanagement.entity.User;
import com.pgmanagement.repository.DirectMessageRepository;
import com.pgmanagement.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Central place to raise a user-facing notification. A single call:
 *   1. persists the Notification row,
 *   2. pushes it live over WebSocket (RealtimePublisher),
 *   3. refreshes the user's live unread badge counts,
 *   4. (Phase 3) emails the user if SMTP is configured.
 *
 * Replaces the scattered {@code notificationRepository.save(Notification.builder()...)}
 * call sites so delivery channels are wired in exactly one location.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final DirectMessageRepository messageRepository;
    private final RealtimePublisher realtime;
    private final MailDeliverer mailDeliverer;

    /** Persist + deliver a notification to a single user. Returns the saved row. */
    @Transactional
    public Notification notify(User user, String message, String type) {
        Notification saved = notificationRepository.save(Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build());

        realtime.notifyUser(user.getEmail(), NotificationDto.from(saved));
        pushBadge(user);
        mailDeliverer.send(user.getEmail(), notificationSubject(type), message);
        return saved;
    }

    /** Recompute and push the user's unread badge counts (notifications + chat messages). */
    public void pushBadge(User user) {
        long notifs = notificationRepository.countByUserAndIsRead(user, false);
        long msgs = messageRepository.countByRecipientAndIsRead(user, false);
        realtime.badge(user.getEmail(), new BadgeCounts(notifs, msgs));
    }

    private String notificationSubject(String type) {
        if (type == null) return "PG Management notification";
        return switch (type) {
            case "RENT", "RENT_REMINDER" -> "Rent update";
            case "COMPLAINT" -> "Complaint update";
            case "MAINTENANCE" -> "Maintenance update";
            case "ELECTRICITY" -> "Electricity bill posted";
            case "REQUEST_APPROVED", "REQUEST_REJECTED" -> "Room request update";
            case "VACATE", "VACATE_REJECTED" -> "Vacate request update";
            case "PAYMENT" -> "Payment received";
            default -> "PG Management notification";
        };
    }
}
