package com.managementcustomerservice.customer.application.dto.view;

import com.managementcustomerservice.customer.domain.model.CustomerStatus;

import java.util.UUID;

public record CustomerView(UUID id, String firstName, String lastName, String identification, String email,
                           String phone, String address, String addressReference, CustomerStatus status) {
}
