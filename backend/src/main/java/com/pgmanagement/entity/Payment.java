package com.pgmanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A rent payment attempt routed through a {@code PaymentGateway}. */
@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rent_record_id", nullable = false)
    private RentRecord rentRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    /** Gateway order/transaction identifiers (sandbox values for the mock gateway). */
    private String gatewayOrderId;
    private String gatewayPaymentId;

    /** e.g. UPI, CARD, NETBANKING — informational. */
    private String method;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.CREATED;

    private String failureReason;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime completedAt;

    public enum PaymentStatus { CREATED, SUCCESS, FAILED }
}
