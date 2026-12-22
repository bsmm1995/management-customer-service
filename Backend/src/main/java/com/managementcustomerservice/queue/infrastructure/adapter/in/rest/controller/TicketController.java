package com.managementcustomerservice.queue.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.generated.api.TicketsApi;
import com.managementcustomerservice.generated.model.CreateTicketRequestDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.generated.model.TicketAssignmentRequestDto;
import com.managementcustomerservice.generated.model.TicketPageResponseDto;
import com.managementcustomerservice.generated.model.TicketSelfServiceRequestDto;
import com.managementcustomerservice.generated.model.TicketStatusDto;
import com.managementcustomerservice.queue.application.port.in.TicketUseCase;
import com.managementcustomerservice.queue.infrastructure.adapter.in.rest.mapper.QueueRestMapper;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class TicketController implements TicketsApi {
    private final TicketUseCase tickets;
    private final QueueRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<TicketPageResponseDto> listTickets(Integer page, Integer size, String search,
                                                             TicketStatusDto status) {
        var result = tickets.list(new PageQuery(page, size, search), mapper.toDomain(status));
        return ResponseEntity.ok(new TicketPageResponseDto(responses.metadata(result), mapper.toTicketDtos(result.rows())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createTicket(CreateTicketRequestDto request) {
        return responses.created(tickets.createAtCounter(request.getCustomerId(), mapper.toDomain(request.getType())));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> requestTicket(TicketSelfServiceRequestDto request) {
        return responses.created(tickets.requestOwn(mapper.toDomain(request.getType())));
    }

    @Override
    public ResponseEntity<Void> assignTicket(UUID id, TicketAssignmentRequestDto request) {
        tickets.assign(id, request.getRegisterId(), request.getCashierId());
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> startTicket(UUID id) {
        tickets.start(id);
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> cancelTicket(UUID id) {
        tickets.cancel(id);
        return responses.noContent();
    }
}
