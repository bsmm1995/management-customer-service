package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "methods")
class MethodEntity extends AuditableEntity {
    private String name;
}
