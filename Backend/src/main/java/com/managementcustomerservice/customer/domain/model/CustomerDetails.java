package com.managementcustomerservice.customer.domain.model;

public record CustomerDetails(String firstName, String lastName, String identification, String email, String phone,
                              String address, String addressReference) {
}
