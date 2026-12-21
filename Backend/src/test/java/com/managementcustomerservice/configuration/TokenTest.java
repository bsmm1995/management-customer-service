package com.managementcustomerservice.configuration;

import com.managementcustomerservice.identity.adapter.outbound.security.JwtTokenIssuer;
import com.managementcustomerservice.identity.application.port.SessionRepository;
import com.managementcustomerservice.shared.domain.Role;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class TokenTest {
    @Test
    void signedSessionIsRejectedAfterRevocation() {
        var config = new SecurityConfiguration();
        var key = config.key(Base64.getEncoder().encodeToString(new byte[32]));
        var accounts = mock(SessionRepository.class);
        var session = UUID.randomUUID();
        when(accounts.isActive(session, 7, Role.ADMIN)).thenReturn(true, false);
        var now = Instant.now();
        var token = new JwtTokenIssuer(config.encoder(key)).issue(7, Role.ADMIN, session, now, now.plusSeconds(60));
        var decoder = config.decoder(key, accounts);
        assertThat(decoder.decode(token).getSubject()).isEqualTo("7");
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtValidationException.class);
    }
}
