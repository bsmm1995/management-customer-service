package com.managementcustomerservice.customer;

public record CustomerView(Long id, String firstName, String lastName, String identification,
                           String email, String phone, String address, String addressReference, String status) {
}
