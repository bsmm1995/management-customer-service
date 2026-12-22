package com.managementcustomerservice.identity.infrastructure.adapter.out.security;

import com.managementcustomerservice.identity.application.port.out.PasswordHasherPort;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
class Pbkdf2PasswordHasherAdapter implements PasswordHasherPort {
    private final PasswordEncoder encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String decoy = encoder.encode(UUID.randomUUID().toString());

    @Override
    public String hash(String password) {
        return encoder.encode(password);
    }

    @Override
    public boolean matches(String password, String hash) {
        boolean matches = encoder.matches(password, hash == null ? decoy : hash);
        return hash != null && matches;
    }
}
