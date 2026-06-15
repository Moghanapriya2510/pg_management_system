package com.pgmanagement.service;

import com.pgmanagement.entity.RentRecord;
import com.pgmanagement.entity.User;
import com.pgmanagement.repository.RentRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Background job that pushes rent-due reminders through {@link NotificationService}
 * (so each reminder is persisted, pushed live over WebSocket, and emailed when SMTP
 * is configured). Runs daily at 9:00 AM and can be triggered manually by an owner.
 *
 * <p>Logic per run:
 * <ol>
 *   <li>Find every PENDING <b>or OVERDUE</b> rent record whose {@code dueDate} is within
 *       {@link #LOOKAHEAD_DAYS} days from today (overdue records are included so they keep
 *       getting reminded, not reminded only once).</li>
 *   <li>For each, notify the tenant AND the PG owner.</li>
 *   <li>Skip records reminded within the last {@link #COOLDOWN_HOURS} hours (anti-spam).</li>
 *   <li>Past-due records are flipped to OVERDUE as a side-effect.</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    /** Remind for rent due within this many days (also covers already-overdue rent). */
    private static final int LOOKAHEAD_DAYS = 3;
    /** Skip records reminded within this window so a re-run doesn't spam. */
    private static final int COOLDOWN_HOURS = 20;

    private static final List<RentRecord.RentStatus> DUE_STATUSES =
            List.of(RentRecord.RentStatus.PENDING, RentRecord.RentStatus.OVERDUE);

    private final RentRecordRepository rentRecordRepository;
    private final NotificationService notificationService;

    /** Daily 9:00 AM auto-run. */
    @Scheduled(cron = "0 0 9 * * *")
    public void scheduledRun() {
        log.info("[ReminderService] Scheduled rent-reminder run starting…");
        int n = sendAllDueReminders();
        log.info("[ReminderService] Scheduled run sent {} reminders.", n);
    }

    /** Remind every tenant (across all owners) whose rent is due within the lookahead window. */
    @Transactional
    public int sendAllDueReminders() {
        LocalDate cutoff = LocalDate.now().plusDays(LOOKAHEAD_DAYS);
        List<RentRecord> due = rentRecordRepository
                .findByStatusInAndDueDateLessThanEqual(DUE_STATUSES, cutoff);
        return sendReminders(due);
    }

    /** Manual trigger by an owner — only reminds tenants in their PGs. */
    @Transactional
    public int sendRemindersForOwner(User owner) {
        List<RentRecord> records = rentRecordRepository
                .findByRoom_PgOwnerAndStatusIn(owner, DUE_STATUSES);
        LocalDate cutoff = LocalDate.now().plusDays(LOOKAHEAD_DAYS);
        List<RentRecord> due = records.stream()
                .filter(r -> r.getDueDate() != null && !r.getDueDate().isAfter(cutoff))
                .toList();
        return sendReminders(due);
    }

    private int sendReminders(List<RentRecord> due) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cooldownCutoff = now.minusHours(COOLDOWN_HOURS);
        int sent = 0;

        for (RentRecord r : due) {
            // Cooldown: skip if reminded within last COOLDOWN_HOURS
            if (r.getReminderSentAt() != null && r.getReminderSentAt().isAfter(cooldownCutoff)) {
                continue;
            }

            boolean overdue = r.getDueDate() != null && r.getDueDate().isBefore(LocalDate.now());
            // Mark OVERDUE if past due
            if (overdue && r.getStatus() == RentRecord.RentStatus.PENDING) {
                r.setStatus(RentRecord.RentStatus.OVERDUE);
            }

            User tenant = r.getTenant();
            User owner = r.getRoom().getPg().getOwner();
            String month = r.getMonth();
            String amount = r.getAmount() != null ? r.getAmount().toPlainString() : "?";
            String dueStr = r.getDueDate() != null ? r.getDueDate().toString() : "soon";

            notificationService.notify(tenant,
                    (overdue ? "OVERDUE: " : "Reminder: ") + "Rent for " + month
                            + " of ₹" + amount + " is due " + (overdue ? "since " : "on ") + dueStr,
                    "RENT_REMINDER");

            notificationService.notify(owner,
                    tenant.getName() + " has " + (overdue ? "OVERDUE" : "due") + " rent for "
                            + month + " (₹" + amount + ")",
                    "RENT_REMINDER");

            r.setReminderSentAt(now);
            rentRecordRepository.save(r);
            sent++;
        }
        return sent;
    }
}
