package com.managementcustomerservice.customer.adapter.inbound.http;

import com.managementcustomerservice.customer.application.Customers;
import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.shared.application.Search;
import contract.api.CustomersApi;
import contract.model.CustomerInput;
import contract.model.Lookup;
import contract.model.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.created;
import static com.managementcustomerservice.shared.adapter.inbound.http.Responses.ok;

@RestController
@RequiredArgsConstructor
public class CustomerController implements CustomersApi {
    private final Customers customers;
    private final CustomerRequestMapper mapper;

    @Override
    public ResponseEntity<?> createCustomer(CustomerInput body) {
        return created(customers.create(mapper.toDetails(body)));
    }

    @Override
    public ResponseEntity<?> register(Registration body) {
        return created(customers.register(mapper.toRegistration(body)));
    }

    @Override
    public ResponseEntity<?> customers(Integer page, Integer size, String search) {
        return ok(customers.search(new Search(page, size, search)));
    }

    @Override
    public ResponseEntity<?> lookup(Lookup body) {
        return ok(customers.lookup(body.getIdentification()));
    }

    @Override
    public ResponseEntity<?> editCustomer(Long id, CustomerInput body) {
        customers.edit(id, mapper.toDetails(body));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> changeCustomerStatus(Long id, contract.model.CustomerState body) {
        customers.changeStatus(id, CustomerStatus.valueOf(body.getStatus().name()));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteCustomer(Long id) {
        customers.delete(id);
        return ResponseEntity.noContent().build();
    }
}
