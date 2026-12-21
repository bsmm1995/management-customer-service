package com.managementcustomerservice.shared.domain.exception;

import lombok.Getter;
import lombok.experimental.Accessors;

import java.io.Serial;

@Getter
@Accessors(fluent = true)
public final class BusinessException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    private final ErrorCode error;

    public BusinessException(ErrorCode error) {
        super(error.name());
        this.error = error;
    }

    public static void require(boolean condition, ErrorCode error) {
        if (!condition) throw new BusinessException(error);
    }

    public static BusinessException notFound() {
        return new BusinessException(CommonError.RESOURCE_NOT_FOUND);
    }
}
