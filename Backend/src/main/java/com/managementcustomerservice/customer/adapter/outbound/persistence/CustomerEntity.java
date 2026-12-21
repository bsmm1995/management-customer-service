package com.managementcustomerservice.customer.adapter.outbound.persistence;

import com.managementcustomerservice.customer.domain.CustomerStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "customers")
public class CustomerEntity extends AuditableEntity {
    private Long userId;
    private String firstName;
    private String lastName;
    private String identification;
    private String email;
    private String phone;
    private String address;
    private String addressReference;
    @Enumerated(EnumType.STRING)
    private CustomerStatus status = CustomerStatus.ACTIVE;
    @Version
    private long version;
}
