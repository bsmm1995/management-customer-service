package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.query;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SearchPatternTest {
    @Test
    void wildcardsTypedByTheUserAreLiteral() {
        assertThat(SearchPattern.containing("50%_a!")).isEqualTo("%50!%!_a!!%");
    }
}
