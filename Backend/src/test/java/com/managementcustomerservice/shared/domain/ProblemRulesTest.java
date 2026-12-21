package com.managementcustomerservice.shared.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemRulesTest {
    @Test
    void missingResourceHasStableHttpMapping() {
        var problem = Problem.missing();
        assertThat(problem.code()).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(problem.status()).isEqualTo(404);
    }

    @Test
    void rejectedTransitionPreservesItsBusinessCode() {
        var conflict = assertThrows(Problem.class, () -> Problem.require(false, "SAME_SERVICE"));
        assertThat(conflict.code()).isEqualTo("SAME_SERVICE");
        assertThat(conflict.status()).isEqualTo(409);
    }
}
