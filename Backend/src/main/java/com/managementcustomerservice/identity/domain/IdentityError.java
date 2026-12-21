package com.managementcustomerservice.identity.domain;

import com.managementcustomerservice.shared.domain.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum IdentityError implements ErrorCode {
    INVALID_RESET_TOKEN(400, "The reset link is invalid or expired."),
    INVALID_CREDENTIALS(401, "Invalid credentials or unavailable account.");

    private final int status;
    private final String message;
}
