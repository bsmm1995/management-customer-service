package com.managementcustomerservice.customer.infrastructure.adapter.in.rest.mapper;

import com.managementcustomerservice.customer.application.dto.command.RegisterCustomerCommand;
import com.managementcustomerservice.customer.application.dto.view.CustomerView;
import com.managementcustomerservice.customer.domain.model.CustomerDetails;
import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.generated.model.CustomerDto;
import com.managementcustomerservice.generated.model.CustomerRequestDto;
import com.managementcustomerservice.generated.model.CustomerStatusDto;
import com.managementcustomerservice.generated.model.RegistrationRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface CustomerRestMapper {
    CustomerDetails toDetails(CustomerRequestDto request);

    CustomerDetails toDetails(RegistrationRequestDto request);

    @Mapping(target = "details", source = "request")
    RegisterCustomerCommand toCommand(RegistrationRequestDto request);

    CustomerStatus toStatus(CustomerStatusDto status);

    CustomerDto toDto(CustomerView customer);

    List<CustomerDto> toDtos(List<CustomerView> customers);
}
