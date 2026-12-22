package com.managementcustomerservice.customer.application.dto.command;

import com.managementcustomerservice.customer.domain.model.CustomerDetails;

public record RegisterCustomerCommand(CustomerDetails details, String username, String password) {
}
