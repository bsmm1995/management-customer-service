package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "payments")
public class PaymentEntity extends AuditableEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private ContractEntity contract;
    private long ticketId;
    @Column(precision = 9, scale = 2)
    private BigDecimal amount;
}
