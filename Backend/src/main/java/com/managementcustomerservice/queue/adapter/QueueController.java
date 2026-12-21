package com.managementcustomerservice.queue.adapter;

import static com.managementcustomerservice.adapter.inbound.http.Responses.*;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.queue.application.CounterService;
import contract.api.QueueApi;
import contract.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QueueController implements QueueApi {
    private final CounterService service;

    public QueueController(CounterService service) { this.service = service; }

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
        return created(service.createTicket(body.getCustomerId(), body.getType().name()));
    }

    @Override
    public ResponseEntity<?> requestTicket(TicketRequest body) {
        return created(service.requestTicket(body.getType().name()));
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
}
