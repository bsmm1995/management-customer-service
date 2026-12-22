package com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response;

import com.managementcustomerservice.generated.model.PageMetadataDto;
import com.managementcustomerservice.generated.model.PaginationDto;
import com.managementcustomerservice.generated.model.ResourceReferenceDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.generated.model.ResponseMetadataDto;
import com.managementcustomerservice.shared.application.dto.PageResult;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.trace.RequestTrace;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.time.Clock;

/**
 * Builds the envelope shared by every successful response.
 */
@Component
@RequiredArgsConstructor
public class ApiResponses {
    private final Clock clock;

    public ResponseMetadataDto metadata() {
        return new ResponseMetadataDto(RequestTrace.currentId(), clock.instant());
    }

    public PageMetadataDto metadata(PageResult<?> result) {
        var pagination = new PaginationDto(result.page(), result.size(), result.total(), result.totalPages(),
            result.page() + 1 < result.totalPages(), result.page() > 0);
        return new PageMetadataDto(RequestTrace.currentId(), clock.instant(), pagination);
    }

    public ResponseEntity<ResourceReferenceResponseDto> created(long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reference(id));
    }

    public ResourceReferenceResponseDto reference(long id) {
        return new ResourceReferenceResponseDto(metadata(), new ResourceReferenceDto(id));
    }

    public ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }
}
