package com.managementcustomerservice.customer.infrastructure.adapter.out.persistence;

import com.managementcustomerservice.customer.application.dto.CustomerView;
import com.managementcustomerservice.customer.domain.model.Customer;
import com.managementcustomerservice.customer.domain.model.CustomerDetails;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
interface CustomerEntityMapper {
    CustomerView toView(CustomerEntity entity);

    @Mapping(target = "accountId", source = "userId")
    @Mapping(target = "details", source = "entity")
    Customer toDomain(CustomerEntity entity);

    CustomerDetails toDetails(CustomerEntity entity);

    @Mapping(target = ".", source = "details")
    @Mapping(target = "userId", source = "accountId")
    @Mapping(target = "version", ignore = true)
    void update(Customer customer, @MappingTarget CustomerEntity entity);
}
