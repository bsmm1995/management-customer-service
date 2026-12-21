package com.managementcustomerservice.identity.application;

import com.managementcustomerservice.identity.application.port.PasswordHasher;
import com.managementcustomerservice.identity.application.port.ResetMailer;
import com.managementcustomerservice.identity.application.port.ResetTokens;
import com.managementcustomerservice.identity.domain.IdentityError;
import com.managementcustomerservice.shared.domain.Problem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class Recovery {
    private final ResetTokens tokens;
    private final ResetMailer mailer;
    private final PasswordHasher passwords;

    public void request(String email) {
        String token = (UUID.randomUUID().toString() + UUID.randomUUID()).replace("-", "");
        // A failed delivery keeps the same public response for known and unknown addresses.
        if (tokens.store(token, email) && !mailer.send(email, token)) tokens.discard(token);
    }

    public void reset(String token, String password) {
        if (!tokens.consume(token, passwords.hash(password))) throw new Problem(IdentityError.INVALID_RESET_TOKEN);
    }
}
