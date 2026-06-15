package com.pgmanagement.service.payment;

import java.math.BigDecimal;

/**
 * Abstraction over a payment provider. The app ships with {@link MockPaymentGateway}
 * (a sandbox), but a real gateway (Razorpay, Stripe, …) can be dropped in by adding
 * another implementation — no change to the calling code.
 */
public interface PaymentGateway {

    /** Create an order/intent with the provider and return its identifiers + outcome. */
    GatewayResult charge(BigDecimal amount, String currency, String receipt, String method);

    /** A normalized result returned by every gateway implementation. */
    record GatewayResult(boolean success, String orderId, String paymentId, String failureReason) {
        public static GatewayResult ok(String orderId, String paymentId) {
            return new GatewayResult(true, orderId, paymentId, null);
        }
        public static GatewayResult failed(String orderId, String reason) {
            return new GatewayResult(false, orderId, null, reason);
        }
    }
}
