package com.managementcustomerservice.identity.application.port;

public interface ResetMailer {
    boolean send(String email, String token);
}
