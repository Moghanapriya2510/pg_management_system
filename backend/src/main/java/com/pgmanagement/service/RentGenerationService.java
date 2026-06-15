package com.pgmanagement.service;

import com.pgmanagement.entity.RentRecord;
import com.pgmanagement.entity.RoomAssignment;
import com.pgmanagement.entity.User;
import com.pgmanagement.repository.RentRecordRepository;
import com.pgmanagement.repository.RoomAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Generates the monthly PENDING rent record for every active tenant. Without this,
 * rent was only ever created once (at room-approval), so no new month was ever billed.
 *
 * <p>Runs on the 1st of each month at 00:30. Idempotent: a record is created only if
 * the tenant has none for that month, so re-runs (or the manual owner trigger) are safe.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RentGenerationService {

    private final RoomAssignmentRepository roomAssignmentRepository;
    private final RentRecordRepository rentRecordRepository;
    private final NotificationService notificationService;

    /** 1st of the month, 00:30. */
    @Scheduled(cron = "0 30 0 1 * *")
    public void scheduledMonthlyGeneration() {
        String month = YearMonth.now().toString(); // e.g. "2026-06"
        log.info("[RentGenerationService] Generating rent for {}…", month);
        int created = generateForMonth(month, roomAssignmentRepository.findByIsActive(true));
        log.info("[RentGenerationService] Created {} rent record(s) for {}.", created, month);
    }

    /** Manually (re)generate the current month's rent for one owner's active tenants. */
    @Transactional
    public int generateForOwner(User owner) {
        String month = YearMonth.now().toString();
        return generateForMonth(month, roomAssignmentRepository.findByRoom_PgOwnerAndIsActive(owner, true));
    }

    @Transactional
    public int generateForMonth(String month, List<RoomAssignment> assignments) {
        int created = 0;
        for (RoomAssignment a : assignments) {
            User tenant = a.getTenant();
            if (tenant == null || a.getRoom() == null) continue;
            // Idempotent: skip if this tenant already has a record for the month.
            if (rentRecordRepository.existsByTenantAndMonth(tenant, month)) continue;

            RentRecord rent = RentRecord.builder()
                    .tenant(tenant)
                    .room(a.getRoom())
                    .month(month)
                    .amount(a.getRoom().getRentAmount())
                    .dueDate(LocalDate.now().withDayOfMonth(5))
                    .status(RentRecord.RentStatus.PENDING)
                    .build();
            rentRecordRepository.save(rent);

            notificationService.notify(tenant,
                    "Rent for " + month + " of ₹" + a.getRoom().getRentAmount()
                            + " has been generated. Due on the 5th.",
                    "RENT");
            created++;
        }
        return created;
    }
}
