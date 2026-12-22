package com.managementcustomerservice.billing.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.billing.application.port.in.PaymentUseCase;
import com.managementcustomerservice.billing.infrastructure.adapter.in.rest.mapper.BillingRestMapper;
import com.managementcustomerservice.generated.api.PaymentsApi;
import com.managementcustomerservice.generated.model.CreatePaymentRequestDto;
import com.managementcustomerservice.generated.model.PaymentPageResponseDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class PaymentController implements PaymentsApi {
    private final PaymentUseCase payments;
    private final BillingRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<PaymentPageResponseDto> listPayments(Integer page, Integer size, String search) {
        var result = payments.list(new PageQuery(page, size, search));
        return ResponseEntity.ok(new PaymentPageResponseDto(responses.metadata(result),
            mapper.toPaymentDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createPayment(CreatePaymentRequestDto request) {
        return responses.created(payments.pay(request.getContractId(), request.getTicketId(), request.getAmount()));
    }

    @Override
    public ResponseEntity<Void> voidPayment(UUID id) {
        payments.voidPayment(id);
        return responses.noContent();
    }
}
