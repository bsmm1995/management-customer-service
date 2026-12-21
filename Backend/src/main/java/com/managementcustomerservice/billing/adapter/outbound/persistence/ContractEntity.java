package com.managementcustomerservice.billing.adapter.outbound.persistence;

import com.managementcustomerservice.billing.domain.ContractStatus;
import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "contracts")
class ContractEntity extends AuditableEntity {
    private Long customerId;
    @Formula("(select c.first_name || ' ' || c.last_name from customers c where c.id = customer_id)")
    private String customerName;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private ServiceEntity service;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "method_id")
    private MethodEntity method;
    private Long previousId;
    private LocalDate startDate;
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    private ContractStatus status;
}
