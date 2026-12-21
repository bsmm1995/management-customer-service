package com.managementcustomerservice.billing.adapter.inbound.http;

import com.managementcustomerservice.billing.application.BillingService;
import com.managementcustomerservice.billing.application.CatalogService;
import com.managementcustomerservice.shared.application.Search;
import contract.api.BillingApi;
import contract.model.ChangeMethod;
import contract.model.ChangePlan;
import contract.model.MethodInput;
import contract.model.NewContract;
import contract.model.NewPayment;
import contract.model.ServiceInput;
import contract.model.TicketLink;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.created;
import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.ok;

@RestController
@RequiredArgsConstructor
public class BillingController implements BillingApi {
    private final BillingService service;
    private final CatalogService catalog;
    private final PlanRequestMapper mapper;

    @Override
    public ResponseEntity<?> services(Integer page, Integer size, String search) {
        return ok(catalog.services(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> methods(Integer page, Integer size, String search) {
        return ok(catalog.methods(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> contracts(Integer page, Integer size, String search, Long customerId) {
        return ok(service.contracts(new Search(page, size, search), customerId));
    }

    @Override
    public ResponseEntity<?> subscribe(NewContract body) {
        return created(service.subscribe(body.getTicketId(), body.getCustomerId(), body.getServiceId(), body.getMethodId(), body.getEndDate()));
    }

    @Override
    public ResponseEntity<?> changePlan(Long id, ChangePlan body) {
        return ok(Map.of("id", service.changePlan(id, body.getTicketId(), body.getServiceId())));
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

    @Override
    public ResponseEntity<?> voidPayment(Long id) {
        service.voidPayment(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> createService(ServiceInput body) {
        return created(catalog.createService(mapper.toDetails(body)));
    }

    @Override
    public ResponseEntity<?> editService(Long id, ServiceInput body) {
        catalog.editService(id, mapper.toDetails(body));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteService(Long id) {
        catalog.deleteService(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> createMethod(MethodInput body) {
        return created(catalog.createMethod(body.getName()));
    }

    @Override
    public ResponseEntity<?> editMethod(Long id, MethodInput body) {
        catalog.editMethod(id, body.getName());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteMethod(Long id) {
        catalog.deleteMethod(id);
        return ResponseEntity.noContent().build();
    }
}
