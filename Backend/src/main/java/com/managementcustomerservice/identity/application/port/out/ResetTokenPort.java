package com.managementcustomerservice.identity.application.port.out;

public interface ResetTokenPort {
    String generate();

    String digest(String token);
}
