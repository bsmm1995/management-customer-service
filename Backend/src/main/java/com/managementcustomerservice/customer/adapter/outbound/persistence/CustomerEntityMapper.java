package com.managementcustomerservice.customer.adapter.outbound.persistence;

import com.managementcustomerservice.customer.application.CustomerDetails;
import com.managementcustomerservice.customer.application.CustomerView;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper
interface CustomerEntityMapper {
    CustomerView toView(CustomerEntity customer);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    void apply(CustomerDetails details, @MappingTarget CustomerEntity customer);
}
