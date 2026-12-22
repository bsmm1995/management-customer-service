package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.adapter;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Contracts and payments are searched by the number of the contract. Numbers start at one, so zero matches nothing.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class RecordNumber {
    private static final long NONE = 0;

    static long parse(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException _) {
            return NONE;
        }
    }
}
