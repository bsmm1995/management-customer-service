package com.managementcustomerservice.identity.application.port.out;

public interface SecretTokenPort {
    String generate();

    String digest(String token);
}
