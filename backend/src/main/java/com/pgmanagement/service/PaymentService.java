package com.pgmanagement.service;

import com.pgmanagement.entity.Payment;
import com.pgmanagement.entity.RentRecord;
import com.pgmanagement.entity.User;
import com.pgmanagement.exception.BadRequestException;
import com.pgmanagement.exception.ForbiddenException;
import com.pgmanagement.exception.NotFoundException;
import com.pgmanagement.repository.PaymentRepository;
import com.pgmanagement.repository.RentRecordRepository;
import com.pgmanagement.service.payment.PaymentGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tenant-facing rent payment. Routes the charge through a {@link PaymentGateway}
 * (sandbox by default), records the attempt, and on success flips the rent record
 * to PAID and notifies both tenant and owner (live + email).
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final RentRecordRepository rentRecordRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;
    private final NotificationService notificationService;

    @Transactional
    public Payment payRent(User tenant, Long rentRecordId, String method) {
        RentRecord rent = rentRecordRepository.findById(rentRecordId)
                .orElseThrow(() -> new NotFoundException("Rent record not found"));

        // Ownership: a tenant can only pay their own rent.
        if (rent.getTenant() == null || !rent.getTenant().getId().equals(tenant.getId())) {
            throw new ForbiddenException("You can only pay your own rent");
        }
        if (rent.getStatus() == RentRecord.RentStatus.PAID) {
            throw new BadRequestException("This rent is already paid");
        }
        if (rent.getAmount() == null) {
            throw new BadRequestException("Rent amount is not set; contact your owner");
        }

        String payMethod = (method == null || method.isBlank()) ? "UPI" : method.trim();
        PaymentGateway.GatewayResult result =
                paymentGateway.charge(rent.getAmount(), "INR", "rent_" + rent.getId(), payMethod);

        Payment payment = Payment.builder()
                .rentRecord(rent)
                .tenant(tenant)
                .amount(rent.getAmount())
                .method(payMethod)
                .gatewayOrderId(result.orderId())
                .gatewayPaymentId(result.paymentId())
                .createdAt(LocalDateTime.now())
                .build();

        if (!result.success()) {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason(result.failureReason());
            paymentRepository.save(payment);
            throw new BadRequestException("Payment failed: " + result.failureReason());
        }

        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setCompletedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        rent.setStatus(RentRecord.RentStatus.PAID);
        rent.setPaidDate(LocalDate.now());
        rentRecordRepository.save(rent);

        // Notify tenant (receipt) and owner (rent received) — live + email.
        notificationService.notify(tenant,
                "Payment successful: ₹" + rent.getAmount() + " for " + rent.getMonth()
                        + " rent (ref " + result.paymentId() + ").",
                "PAYMENT");
        User owner = rent.getRoom() != null && rent.getRoom().getPg() != null
                ? rent.getRoom().getPg().getOwner() : null;
        if (owner != null) {
            notificationService.notify(owner,
                    tenant.getName() + " paid ₹" + rent.getAmount() + " rent for " + rent.getMonth() + ".",
                    "PAYMENT");
        }
        return payment;
    }
}
