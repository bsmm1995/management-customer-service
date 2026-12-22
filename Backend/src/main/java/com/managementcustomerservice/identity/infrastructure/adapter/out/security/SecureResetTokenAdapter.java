package com.managementcustomerservice.identity.infrastructure.adapter.out.security;

import com.managementcustomerservice.identity.application.port.out.ResetTokenPort;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Component
class SecureResetTokenAdapter implements ResetTokenPort {
    private static final int TOKEN_BYTES = 32;
    private static final String DIGEST = "SHA-256";
    private final SecureRandom random = new SecureRandom();

    @Override
    public String generate() {
        byte[] token = new byte[TOKEN_BYTES];
        random.nextBytes(token);
        return HexFormat.of().formatHex(token);
    }

    @Override
    public String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance(DIGEST).digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
