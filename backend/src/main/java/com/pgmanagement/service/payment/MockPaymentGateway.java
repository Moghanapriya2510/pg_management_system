package com.pgmanagement.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Sandbox gateway used when no real provider keys are configured. It mimics a
 * provider round-trip (order id + payment id) without contacting any external
 * service. Set {@code app.payment.mock-always-succeed=false} to simulate failures.
 */
@Component
@Slf4j
public class MockPaymentGateway implements PaymentGateway {

    @Value("${app.payment.mock-always-succeed:true}")
    private boolean alwaysSucceed;

    @Override
    public GatewayResult charge(BigDecimal amount, String currency, String receipt, String method) {
        String orderId = "order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        if (!alwaysSucceed) {
            log.info("[MockPaymentGateway] Simulated FAILURE for {} {} ({})", currency, amount, receipt);
            return GatewayResult.failed(orderId, "Simulated gateway decline (mock mode)");
        }
        String paymentId = "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        log.info("[MockPaymentGateway] Simulated SUCCESS {} for {} {} via {}", paymentId, currency, amount, method);
        return GatewayResult.ok(orderId, paymentId);
    }
}
