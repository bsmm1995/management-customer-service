package com.managementcustomerservice.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.ErrorCode;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

public final class BusinessAssertions {
    private BusinessAssertions() {
    }

    public static void assertRejected(ErrorCode expected, ThrowingCallable action) {
        assertThatThrownBy(action).isInstanceOfSatisfying(BusinessException.class,
            failure -> assertThat(failure.error()).isEqualTo(expected));
    }
}
