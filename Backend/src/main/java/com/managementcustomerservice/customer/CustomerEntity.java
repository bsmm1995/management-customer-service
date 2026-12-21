package com.managementcustomerservice.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "customers")
@SQLRestriction("deleted_at IS NULL")
public class CustomerEntity extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    String firstName;
    String lastName;
    String identification;
    String email;
    String phone;
    String address;
    String addressReference;
    String status = "ACTIVE";
    @Version
    long version;

    protected CustomerEntity() {
    }

    void update(String firstName, String lastName, String identification, String email,
                String phone, String address, String addressReference) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.identification = identification;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.addressReference = addressReference;
    }

    CustomerView view() {
        return new CustomerView(id, firstName, lastName, identification, email, phone, address, addressReference, status);
    }
}
