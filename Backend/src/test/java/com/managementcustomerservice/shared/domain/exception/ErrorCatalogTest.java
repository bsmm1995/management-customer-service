package com.managementcustomerservice.shared.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import com.managementcustomerservice.billing.domain.exception.BillingError;
import com.managementcustomerservice.identity.domain.exception.IdentityError;
import com.managementcustomerservice.queue.domain.exception.QueueError;

import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

class ErrorCatalogTest {
    @Test
    void codesAreUniqueAndDescribed() {
        var catalog = Stream.<ErrorCode[]>of(CommonError.values(), IdentityError.values(), QueueError.values(),
            BillingError.values()).flatMap(Stream::of).toList();
        assertThat(catalog).extracting(ErrorCode::name).doesNotHaveDuplicates();
        assertThat(catalog).allSatisfy(error -> {
            assertThat(error.message()).isNotBlank();
            assertThat(error.kind()).isNotNull();
        });
    }
}
