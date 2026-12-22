package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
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
public class ServicePlanEntity extends AuditableEntity {
    private String name;
    private String description;
    private String equipment;
    private long speedMbps;
    @Column(precision = 9, scale = 2)
    private BigDecimal price;
}
