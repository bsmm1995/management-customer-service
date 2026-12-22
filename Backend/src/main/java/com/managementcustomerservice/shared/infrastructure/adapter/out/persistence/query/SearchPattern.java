package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Literal search. Queries must declare {@code escape '!'} so wildcards typed by the user have no special meaning.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SearchPattern {
    public static String containing(String text) {
        return "%" + text.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
