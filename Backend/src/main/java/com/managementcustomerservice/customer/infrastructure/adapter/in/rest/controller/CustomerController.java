package com.managementcustomerservice.customer.infrastructure.adapter.in.rest.controller;

import com.managementcustomerservice.customer.application.port.in.CustomerManagementUseCase;
import com.managementcustomerservice.customer.application.port.in.CustomerRegistrationUseCase;
import com.managementcustomerservice.customer.infrastructure.adapter.in.rest.mapper.CustomerRestMapper;
import com.managementcustomerservice.generated.api.CustomersApi;
import com.managementcustomerservice.generated.model.CustomerLookupRequestDto;
import com.managementcustomerservice.generated.model.CustomerPageResponseDto;
import com.managementcustomerservice.generated.model.CustomerRequestDto;
import com.managementcustomerservice.generated.model.CustomerResponseDto;
import com.managementcustomerservice.generated.model.CustomerStatusRequestDto;
import com.managementcustomerservice.generated.model.RegistrationRequestDto;
import com.managementcustomerservice.generated.model.ResourceReferenceResponseDto;
import com.managementcustomerservice.shared.application.dto.PageQuery;
import com.managementcustomerservice.shared.infrastructure.adapter.in.rest.response.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class CustomerController implements CustomersApi {
    private final CustomerRegistrationUseCase registration;
    private final CustomerManagementUseCase customers;
    private final CustomerRestMapper mapper;
    private final ApiResponses responses;

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> registerCustomer(RegistrationRequestDto request) {
        return responses.created(registration.register(mapper.toCommand(request)));
    }

    @Override
    public ResponseEntity<CustomerPageResponseDto> listCustomers(Integer page, Integer size, String search) {
        var result = customers.search(new PageQuery(page, size, search));
        return ResponseEntity.ok(new CustomerPageResponseDto(responses.metadata(result), mapper.toDtos(result.rows())));
    }

    @Override
    public ResponseEntity<CustomerResponseDto> findCustomerByIdentification(CustomerLookupRequestDto request) {
        var customer = customers.findByIdentification(request.getIdentification());
        return ResponseEntity.ok(new CustomerResponseDto(responses.metadata(), mapper.toDto(customer)));
    }

    @Override
    public ResponseEntity<ResourceReferenceResponseDto> createCustomer(CustomerRequestDto request) {
        return responses.created(customers.create(mapper.toDetails(request)));
    }

    @Override
    public ResponseEntity<Void> updateCustomer(UUID id, CustomerRequestDto request) {
        customers.update(id, mapper.toDetails(request));
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> changeCustomerStatus(UUID id, CustomerStatusRequestDto request) {
        customers.changeStatus(id, mapper.toStatus(request.getStatus()));
        return responses.noContent();
    }

    @Override
    public ResponseEntity<Void> deleteCustomer(UUID id) {
        customers.retire(id);
        return responses.noContent();
    }
}
