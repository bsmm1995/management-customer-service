package com.managementcustomerservice.shared.application.dto;

import com.managementcustomerservice.shared.domain.exception.BusinessException;
import com.managementcustomerservice.shared.domain.exception.CommonError;

public record PageQuery(int page, int size, String text) {
    private static final int MAX_SIZE = 100;
    private static final int MAX_PAGE = 1_000_000;

    public PageQuery {
        BusinessException.require(size > 0 && size <= MAX_SIZE && page >= 0 && page <= MAX_PAGE,
            CommonError.VALIDATION_FAILED);
        text = text == null ? "" : text.strip().replaceAll("\\s+", " ");
    }

    public PageQuery(int page, int size) {
        this(page, size, null);
    }

    public int offset() {
        return page * size;
    }
}
