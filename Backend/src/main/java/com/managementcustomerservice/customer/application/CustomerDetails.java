package com.managementcustomerservice.customer.application;

public record CustomerDetails(String firstName, String lastName, String identification,
                              String email, String phone, String address, String addressReference) {
}
