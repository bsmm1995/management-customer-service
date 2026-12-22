package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.billing.domain.model.ContractStatus;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "contracts")
public class ContractEntity extends AuditableEntity {
    @Setter(AccessLevel.NONE)
    @Column(insertable = false, updatable = false)
    private Long number;
    private UUID customerId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ServicePlanEntity service;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "method_id")
    private PaymentMethodEntity method;
    private UUID previousId;
    @Column(precision = 9, scale = 2)
    private BigDecimal monthlyPrice;
    private LocalDate startDate;
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    private ContractStatus status;
}
