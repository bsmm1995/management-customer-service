package com.managementcustomerservice.customer.application;

import com.managementcustomerservice.customer.domain.CustomerStatus;

public record CustomerView(Long id, String firstName, String lastName, String identification, String email,
                           String phone, String address, String addressReference, CustomerStatus status) {
}
