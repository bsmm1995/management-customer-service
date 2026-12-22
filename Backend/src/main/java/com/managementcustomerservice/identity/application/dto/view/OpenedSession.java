package com.managementcustomerservice.identity.application.dto.view;

import java.time.Duration;

/**
 * The secret restores the session after the page is reloaded. The browser must keep it out of reach of scripts.
 */
public record OpenedSession(IssuedToken token, String secret, Duration lifetime) {
    @Override
    public String toString() {
        return "OpenedSession[lifetime=" + lifetime + "]";
    }
}
