package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "payments")
public class PaymentEntity extends AuditableEntity {
    @Setter(AccessLevel.NONE)
    @Column(insertable = false, updatable = false)
    private Long number;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private ContractEntity contract;
    private UUID ticketId;
    @Column(precision = 9, scale = 2)
    private BigDecimal amount;
}
