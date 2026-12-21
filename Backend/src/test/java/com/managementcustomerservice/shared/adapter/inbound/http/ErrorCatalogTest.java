package com.managementcustomerservice.shared.adapter.inbound.http;

import com.managementcustomerservice.billing.domain.BillingError;
import com.managementcustomerservice.identity.domain.IdentityError;
import com.managementcustomerservice.queue.domain.QueueError;
import com.managementcustomerservice.shared.domain.CommonError;
import com.managementcustomerservice.shared.domain.ErrorCode;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorCatalogTest {
    private final List<ErrorCode> catalog = Stream.<ErrorCode[]>of(CommonError.values(), IdentityError.values(),
        QueueError.values(), BillingError.values()).flatMap(Stream::of).toList();

    @Test
    void codesAreUniqueAndUseErrorStatuses() {
        assertThat(catalog).extracting(ErrorCode::name).doesNotHaveDuplicates();
        assertThat(catalog).allSatisfy(error -> {
            assertThat(error.status()).isBetween(400, 599);
            assertThat(error.message()).isNotBlank();
        });
    }

    @Test
    void contractDocumentsTheSameCodesStatusesAndMessages() throws Exception {
        var errors = catalog.stream().collect(Collectors.toMap(ErrorCode::name, Function.identity()));
        JsonNode contract;
        try (var stream = getClass().getResourceAsStream("/static/openapi.yaml")) {
            contract = YAMLMapper.builder().build().readTree(stream);
        }
        contract.at("/components/responses").properties().forEach(response -> {
            var example = response.getValue().at("/content/application~1json/example/error");
            assertThat(errors).containsKey(response.getKey());
            assertThat(example.get("code").asString()).isEqualTo(response.getKey());
            assertThat(example.get("message").asString()).isEqualTo(errors.get(response.getKey()).message());
        });
        contract.get("paths").properties().forEach(path -> path.getValue().properties().forEach(operation ->
            operation.getValue().get("responses").properties().forEach(response -> {
                var reference = response.getValue().path("$ref").asString("");
                if (reference.isEmpty()) return;
                var error = errors.get(reference.substring(reference.lastIndexOf('/') + 1));
                assertThat(response.getKey()).isEqualTo(Integer.toString(error.status()));
            })));
    }
}
