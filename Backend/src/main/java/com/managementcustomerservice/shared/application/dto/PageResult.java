package com.managementcustomerservice.shared.application.dto;

import java.util.List;

public record PageResult<T>(List<T> rows, int page, int size, long total) {
    public PageResult {
        rows = List.copyOf(rows);
    }

    public long totalPages() {
        return Math.ceilDiv(total, size);
    }
}
