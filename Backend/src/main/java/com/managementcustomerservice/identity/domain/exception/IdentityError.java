package com.managementcustomerservice.identity.domain.exception;

import com.managementcustomerservice.shared.domain.exception.ErrorCode;
import com.managementcustomerservice.shared.domain.exception.ErrorKind;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum IdentityError implements ErrorCode {
    INVALID_RESET_TOKEN(ErrorKind.INVALID, "The reset link is invalid or expired."),
    INVALID_CREDENTIALS(ErrorKind.UNAUTHENTICATED, "Invalid credentials or unavailable account."),
    INVALID_ACCOUNT_STATE(ErrorKind.CONFLICT, "The account state does not allow this change."),
    CASHIER_UNAVAILABLE(ErrorKind.CONFLICT, "The cashier account is not active.");

    private final ErrorKind kind;
    private final String message;
}
