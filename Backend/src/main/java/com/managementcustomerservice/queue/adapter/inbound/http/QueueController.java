package com.managementcustomerservice.queue.adapter.inbound.http;

import com.managementcustomerservice.queue.application.CounterService;
import com.managementcustomerservice.queue.domain.ActivityGroup;
import com.managementcustomerservice.queue.domain.TicketType;
import com.managementcustomerservice.shared.application.DateRange;
import com.managementcustomerservice.shared.application.Search;
import contract.api.QueueApi;
import contract.model.Assignment;
import contract.model.NewTicket;
import contract.model.RegisterInput;
import contract.model.RouteTicket;
import contract.model.TicketRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.created;
import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.ok;

@RestController
@RequiredArgsConstructor
public class QueueController implements QueueApi {
    private final CounterService service;

    @Override
    public ResponseEntity<?> registers(Integer page, Integer size, String search) {
        return ok(service.registers(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> assign(Long id, Assignment body) {
        service.assign(id, body.getCashierId());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> unassign(Long id, Long cashierId) {
        service.unassign(id, cashierId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> openRegister(Long id) {
        service.openRegister(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> closeRegister(Long id) {
        service.closeRegister(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> tickets(Integer page, Integer size, String search, String status) {
        return ok(service.tickets(new Search(page, size, search), status));
    }

    @Override
    public ResponseEntity<?> createTicket(NewTicket body) {
        return created(service.createTicket(body.getCustomerId(), TicketType.valueOf(body.getType().name())));
    }

    @Override
    public ResponseEntity<?> requestTicket(TicketRequest body) {
        return created(service.requestTicket(TicketType.valueOf(body.getType().name())));
    }

    @Override
    public ResponseEntity<?> routeTicket(Long id, RouteTicket body) {
        service.routeTicket(id, body.getRegisterId(), body.getCashierId());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> startTicket(Long id) {
        service.startTicket(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteTicket(Long id) {
        service.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> createRegister(RegisterInput body) {
        return created(service.createRegister(body.getName()));
    }

    @Override
    public ResponseEntity<?> editRegister(Long id, RegisterInput body) {
        service.editRegister(id, body.getName());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteRegister(Long id) {
        service.deleteRegister(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> activity(String group, LocalDate from, LocalDate to, Integer page, Integer size) {
        return ok(service.activity(ActivityGroup.valueOf(group), new DateRange(from, to), new Search(page, size, null)));
    }
}
