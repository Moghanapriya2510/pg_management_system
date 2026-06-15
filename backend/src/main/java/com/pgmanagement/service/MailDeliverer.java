package com.pgmanagement.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Sends notification emails. When SMTP is configured (set SPRING_MAIL_HOST etc.),
 * Spring Boot auto-creates a {@link JavaMailSender} and real email is sent. When it
 * is not configured, no JavaMailSender bean exists and we simply log the message —
 * so the notification flow works in every environment without an SMTP account.
 */
@Component
@Slf4j
public class MailDeliverer {

    private final JavaMailSender mailSender; // null when SMTP isn't configured
    private final String from;

    public MailDeliverer(ObjectProvider<JavaMailSender> mailSenderProvider,
                         @Value("${app.mail.from:no-reply@pgmanagement.local}") String from) {
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.from = from;
    }

    public void send(String toEmail, String subject, String body) {
        if (toEmail == null || toEmail.isBlank()) return;
        if (mailSender == null) {
            log.info("[MAIL (log-only, no SMTP) → {}] {} — {}", toEmail, subject, body);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(toEmail);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            // Never let an email failure break the originating business transaction.
            log.warn("Email to {} failed: {}", toEmail, e.getMessage());
        }
    }
}
