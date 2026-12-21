package com.managementcustomerservice.billing.adapter;

import static com.managementcustomerservice.adapter.inbound.http.Responses.*;
import com.managementcustomerservice.shared.application.Search;
import com.managementcustomerservice.billing.application.BillingService;
import contract.api.BillingApi;
import contract.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BillingController implements BillingApi {
    private final BillingService service;

    public BillingController(BillingService service) { this.service = service; }

    @Override
    public ResponseEntity<?> services(Integer page, Integer size, String search) {
        return ok(service.services(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> methods(Integer page, Integer size, String search) {
        return ok(service.methods(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> contracts(Integer page, Integer size, String search) {
        return ok(service.contracts(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> subscribe(NewContract body) {
        return created(service.subscribe(body.getTicketId(), body.getCustomerId(), body.getServiceId(), body.getMethodId(), body.getEndDate()));
    }

    @Override
    public ResponseEntity<?> changePlan(Long id, ChangePlan body) {
        return ok(java.util.Map.of("id", service.changePlan(id, body.getTicketId(), body.getServiceId())));
    }

    @Override
    public ResponseEntity<?> changeMethod(Long id, ChangeMethod body) {
        service.changeMethod(id, body.getTicketId(), body.getMethodId());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> cancel(Long id, TicketLink body) {
        service.cancel(id, body.getTicketId());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> archive(Long id) {
        service.archive(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> pay(NewPayment body) {
        return created(service.pay(body.getContractId(), body.getTicketId(), body.getAmount()));
    }

    @Override
    public ResponseEntity<?> payments(Integer page, Integer size, String search) {
        return ok(service.payments(new Search(page, size, search)));
    }
}
