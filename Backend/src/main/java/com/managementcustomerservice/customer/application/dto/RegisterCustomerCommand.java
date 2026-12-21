package com.managementcustomerservice.customer.application.dto;

import com.managementcustomerservice.customer.domain.model.CustomerDetails;

public record RegisterCustomerCommand(CustomerDetails details, String username, String password) {
}
