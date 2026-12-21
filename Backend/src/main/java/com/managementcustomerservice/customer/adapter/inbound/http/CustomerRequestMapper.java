package com.managementcustomerservice.customer.adapter.inbound.http;

import com.managementcustomerservice.customer.application.CustomerDetails;
import com.managementcustomerservice.customer.application.CustomerRegistration;
import contract.model.CustomerInput;
import contract.model.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CustomerRequestMapper {
    CustomerDetails toDetails(CustomerInput input);

    CustomerDetails toDetails(Registration input);

    @Mapping(target = "details", source = "input")
    CustomerRegistration toRegistration(Registration input);
}
