package com.managementcustomerservice.identity.infrastructure.adapter.out.mail;

import com.managementcustomerservice.identity.infrastructure.config.IdentityProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends the link after commit and outside the request, so the response time does not reveal registered addresses.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class PasswordResetMailListener {
    private static final String SENDER = "support@example.org";
    private static final String SUBJECT = "Restablecer contraseña";
    private static final String BODY = """
        Recibimos una solicitud para restablecer tu contraseña. El enlace vence en 15 minutos:

        %s/reset#%s

        Si no la solicitaste, ignora este mensaje.
        """;
    private final JavaMailSender mailSender;
    private final IdentityProperties properties;

    @Async
    @TransactionalEventListener
    void send(PasswordResetRequested request) {
        var message = new SimpleMailMessage();
        message.setTo(request.email());
        message.setFrom(SENDER);
        message.setSubject(SUBJECT);
        message.setText(BODY.formatted(properties.publicUrl(), request.token()));
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            // The message of the exception may contain the address, so only its type is logged.
            log.warn("Password reset mail could not be delivered: {}", exception.getClass().getSimpleName());
        }
    }
}
