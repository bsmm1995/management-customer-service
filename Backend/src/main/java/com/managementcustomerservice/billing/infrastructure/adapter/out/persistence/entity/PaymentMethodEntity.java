package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "methods")
public class PaymentMethodEntity extends AuditableEntity {
    private String name;
}
