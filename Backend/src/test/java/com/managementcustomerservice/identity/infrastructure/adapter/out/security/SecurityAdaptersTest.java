package com.managementcustomerservice.identity.infrastructure.adapter.out.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.managementcustomerservice.shared.domain.model.Role;
import com.managementcustomerservice.shared.infrastructure.adapter.out.security.TokenClaims;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

class SecurityAdaptersTest {
    private static final String KEY = Base64.getEncoder().encodeToString("sample-signing-key-with-32-bytes".getBytes(StandardCharsets.UTF_8));

    @Test
    void passwordHashesAreSaltedAndVerifiable() {
        var hasher = new Pbkdf2PasswordHasherAdapter();
        String hash = hasher.hash("Sample123");
        assertThat(hash).doesNotContain("Sample123").isNotEqualTo(hasher.hash("Sample123"));
        assertThat(hasher.matches("Sample123", hash)).isTrue();
        assertThat(hasher.matches("Other123", hash)).isFalse();
        assertThat(hasher.matches("Sample123", null)).isFalse();
    }

    @Test
    void resetTokensAreRandomAndOnlyTheirDigestIsStable() {
        var tokens = new SecureResetTokenAdapter();
        String token = tokens.generate();
        assertThat(token).matches("[0-9a-f]{64}").isNotEqualTo(tokens.generate());
        assertThat(tokens.digest(token)).isEqualTo(tokens.digest(token)).isNotEqualTo(token);
    }

    @Test
    void issuedTokenCarriesTheSessionAndRole() {
        var now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        var account = UUID.randomUUID();
        var session = UUID.randomUUID();
        var key = new SecretKeySpec(Base64.getDecoder().decode(KEY), "HmacSHA256");
        String token = new JwtTokenIssuerAdapter(new NimbusJwtEncoder(new ImmutableSecret<>(key)))
            .issue(account, Role.CASHIER, session, now, now.plusSeconds(60));
        var decoded = NimbusJwtDecoder.withSecretKey(key).build().decode(token);
        assertThat(decoded.getSubject()).isEqualTo(account.toString());
        assertThat(decoded.getId()).isEqualTo(session.toString());
        assertThat(decoded.getClaimAsString(TokenClaims.ROLE)).isEqualTo("CASHIER");
    }
}
