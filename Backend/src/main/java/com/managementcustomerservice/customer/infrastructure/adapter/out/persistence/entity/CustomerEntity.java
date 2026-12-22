package com.managementcustomerservice.customer.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.customer.domain.model.CustomerStatus;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "customers")
public class CustomerEntity extends AuditableEntity {
    private UUID userId;
    private String firstName;
    private String lastName;
    private String identification;
    private String email;
    private String phone;
    private String address;
    private String addressReference;
    @Enumerated(EnumType.STRING)
    private CustomerStatus status;
    @Version
    private long version;
}
