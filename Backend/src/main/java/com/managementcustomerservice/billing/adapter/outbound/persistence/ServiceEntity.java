package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "services")
class ServiceEntity extends AuditableEntity {
    private String name;
    private String description;
    private String equipment;
    private long speedMbps;
    @Column(precision = 9, scale = 2)
    private BigDecimal price;
}
