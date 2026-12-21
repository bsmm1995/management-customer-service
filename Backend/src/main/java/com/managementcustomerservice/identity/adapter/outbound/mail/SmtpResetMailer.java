package com.managementcustomerservice.identity.adapter.outbound.mail;

import com.managementcustomerservice.identity.application.port.ResetMailer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Slf4j
@Component
class SmtpResetMailer implements ResetMailer {
    private static final String SENDER = "support@example.org";
    private static final String SUBJECT = "Password reset";
    private static final String BODY = "This link expires in 15 minutes: %s/reset#%s";
    private final JavaMailSender mailSender;
    private final String baseUrl;

    SmtpResetMailer(JavaMailSender mailSender, @Value("${app.public-url}") String baseUrl) {
        this.mailSender = mailSender;
        this.baseUrl = baseUrl;
    }

    @Override
    public boolean send(String email, String token) {
        var message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom(SENDER);
        message.setSubject(SUBJECT);
        message.setText(BODY.formatted(baseUrl, token));
        try {
            mailSender.send(message);
            return true;
        } catch (MailException _) {
            log.warn("Password reset mail failed");
            return false;
        }
    }
}
