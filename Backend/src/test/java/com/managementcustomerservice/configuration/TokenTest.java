package com.managementcustomerservice.configuration;

import com.managementcustomerservice.identity.application.Accounts;
import com.managementcustomerservice.identity.application.Recovery;
import com.managementcustomerservice.shared.adapter.Actor;
import com.managementcustomerservice.shared.adapter.Database;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class TokenTest {
    @Test
    void signedSessionIsRejectedAfterRevocation() {
        var config = new SecurityConfiguration();
        var key = config.key(Base64.getEncoder().encodeToString(new byte[32]));
        var db = mock(Database.class);
        var passwords = mock(PasswordEncoder.class);
        var accounts = new Accounts(db, mock(Actor.class), passwords, config.encoder(key), mock(Recovery.class));
        when(db.one(contains("lower(username)"), eq("operator1"))).thenReturn(Map.of("id", 7L));
        when(db.one(contains("password_hash"), eq(7L))).thenReturn(Map.of("password_hash", "hash", "role", "ADMIN"));
        when(passwords.matches("Sample123", "hash")).thenReturn(true);
        when(db.exists(contains("sessions"), any(UUID.class), eq(7L), eq("ADMIN"))).thenReturn(true, false);
        var token = accounts.login("operator1", "Sample123").get("token");
        var decoder = config.decoder(key, db);
        assertThat(decoder.decode(token).getSubject()).isEqualTo("7");
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtValidationException.class);
    }
}
