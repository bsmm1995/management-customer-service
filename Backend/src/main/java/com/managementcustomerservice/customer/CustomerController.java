package com.managementcustomerservice.customer;

import contract.api.CustomersApi;
import contract.model.CustomerInput;
import contract.model.Lookup;
import contract.model.Registration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import static com.managementcustomerservice.adapter.inbound.http.Responses.created;
import static com.managementcustomerservice.adapter.inbound.http.Responses.ok;

@RestController
public class CustomerController implements CustomersApi {
    private final Customers customers;

    public CustomerController(Customers customers) {
        this.customers = customers;
    }

    @Override
    public ResponseEntity<?> createCustomer(CustomerInput body) {
        return created(customers.create(body));
    }

    @Override
    public ResponseEntity<?> register(Registration body) {
        return created(customers.register(body));
    }

    @Override
    public ResponseEntity<?> customers(Integer page, Integer size, String search) {
        return ok(customers.search(page, size, search));
    }

    @Override
    public ResponseEntity<?> lookup(Lookup body) {
        return ok(customers.lookup(body.getIdentification()));
    }

    @Override
    public ResponseEntity<?> editCustomer(Long id, CustomerInput body) {
        customers.edit(id, body);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> changeCustomerStatus(Long id, contract.model.CustomerState body) {
        customers.changeStatus(id, body.getStatus().name());
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<?> deleteCustomer(Long id) {
        customers.delete(id);
        return ResponseEntity.noContent().build();
    }
}
