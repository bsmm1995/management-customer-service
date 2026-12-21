package com.managementcustomerservice.shared.domain;

import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
public final class Problem extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final ErrorCode error;

    public Problem(ErrorCode error) {
        super(error.name());
        this.error = error;
    }

    public static void require(boolean condition, ErrorCode error) {
        if (!condition) throw new Problem(error);
    }

    public static Problem missing() {
        return new Problem(CommonError.RESOURCE_NOT_FOUND);
    }
}
