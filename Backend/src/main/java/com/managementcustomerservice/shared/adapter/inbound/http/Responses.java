package com.managementcustomerservice.shared.adapter.inbound.http;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.managementcustomerservice.shared.application.Page;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class Responses {
    private Responses() {
    }

    public record Pagination(int page, int size, long totalElements, long totalPages,
                             boolean hasNext, boolean hasPrevious) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Meta(String requestId, Instant timestamp, Pagination pagination) {
    }

    public record Success<T>(Meta meta, T data) {
    }

    public record Detail(String field, String code, String message) {
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Fault(String code, String message, List<Detail> details) {
    }

    public record Failure(Meta meta, Fault error) {
    }

    static Meta meta(Pagination pagination) {
        return new Meta(MDC.get(RequestLogFilter.REQUEST_ID), Instant.now(), pagination);
    }

    public static ResponseEntity<?> ok(Object data) {
        if (data instanceof Page<?> result) {
            long pages = Math.ceilDiv(result.total(), result.size());
            var pagination = new Pagination(result.page(), result.size(), result.total(), pages,
                result.page() + 1 < pages, result.page() > 0);
            return ResponseEntity.ok(new Success<>(meta(pagination), result.rows()));
        }
        return ResponseEntity.ok(new Success<>(meta(null), data));
    }

    public static ResponseEntity<?> created(long id) {
        return ResponseEntity.status(201).body(new Success<>(meta(null), Map.of("id", id)));
    }
}
