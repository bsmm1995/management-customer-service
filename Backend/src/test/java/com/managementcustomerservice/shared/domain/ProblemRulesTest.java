package com.managementcustomerservice.shared.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemRulesTest {
    @Test
    void missingResourceHasStableHttpMapping() {
        var problem = Problem.missing();
        assertThat(problem.error()).isEqualTo(CommonError.RESOURCE_NOT_FOUND);
        assertThat(problem.error().status()).isEqualTo(404);
    }

    @Test
    void rejectedTransitionPreservesItsBusinessCode() {
        var conflict = assertThrows(Problem.class, () -> Problem.require(false, CommonError.CONFLICT));
        assertThat(conflict.error()).isEqualTo(CommonError.CONFLICT);
        assertThat(conflict.error().status()).isEqualTo(409);
    }
}
