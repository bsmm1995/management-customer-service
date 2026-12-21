package com.managementcustomerservice.shared.application;

import java.util.List;

public record Page<T>(List<T> rows, int page, int size, long total) {
    public Page {
        rows = List.copyOf(rows);
    }
}
