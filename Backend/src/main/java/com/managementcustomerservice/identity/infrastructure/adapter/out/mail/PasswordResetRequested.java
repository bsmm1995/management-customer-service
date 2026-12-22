package com.managementcustomerservice.identity.infrastructure.adapter.out.mail;

record PasswordResetRequested(String email, String token) {
}
