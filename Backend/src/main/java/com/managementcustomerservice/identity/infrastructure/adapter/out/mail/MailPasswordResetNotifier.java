package com.managementcustomerservice.identity.infrastructure.adapter.out.mail;

import com.managementcustomerservice.identity.application.port.out.PasswordResetNotifierPort;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class MailPasswordResetNotifier implements PasswordResetNotifierPort {
    private final ApplicationEventPublisher events;

    @Override
    public void sendResetLink(String email, String token) {
        events.publishEvent(new PasswordResetRequested(email, token));
    }
}
