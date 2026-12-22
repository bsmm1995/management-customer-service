package com.managementcustomerservice.customer.application.dto.view;

import com.managementcustomerservice.customer.domain.model.CustomerStatus;

public record CustomerView(Long id, String firstName, String lastName, String identification, String email,
                           String phone, String address, String addressReference, CustomerStatus status) {
}
