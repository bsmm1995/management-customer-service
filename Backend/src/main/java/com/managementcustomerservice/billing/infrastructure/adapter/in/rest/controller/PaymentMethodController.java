package com.managementcustomerservice.billing.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.billing.application.port.in.PaymentMethodUseCase;
import com.managementcustomerservice.billing.infrastructure.adapter.in.rest.mapper.BillingRestMapper;
import com.managementcustomerservice.generated.api.PaymentMethodsApi;
import com.managementcustomerservice.generated.model.PaymentMethodPageResponseDto;
import com.managementcustomerservice.generated.model.PaymentMethodRequestDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class PaymentMethodController implements PaymentMethodsApi {
    private final PaymentMethodUseCase methods;
    private final BillingRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<PaymentMethodPageResponseDto> listPaymentMethods(Integer page, Integer size, String search) {
        var result = methods.list(new PageQuery(page, size, search));
        return ResponseEntity.ok(new PaymentMethodPageResponseDto(responses.metadata(result),
            mapper.toMethodDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createPaymentMethod(PaymentMethodRequestDto request) {
        return responses.created(methods.create(request.getName()));
    }

    @Override
    public ResponseEntity<Void> updatePaymentMethod(UUID id, PaymentMethodRequestDto request) {
        methods.rename(id, request.getName());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> deletePaymentMethod(UUID id) {
        methods.retire(id);
        return responses.noContent();
    }
}
