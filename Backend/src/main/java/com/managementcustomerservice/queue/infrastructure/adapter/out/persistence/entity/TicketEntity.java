package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity;

import com.managementcustomerservice.queue.domain.model.TicketStatus;
import com.managementcustomerservice.queue.domain.model.TicketType;
import com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "tickets")
public class TicketEntity extends AuditableEntity {
    private LocalDate businessDay;
    private String code;
    private UUID customerId;
    private UUID cashierId;
    private UUID managerId;
    private UUID registerId;
    @Enumerated(EnumType.STRING)
    private TicketType type;
    @Enumerated(EnumType.STRING)
    private TicketStatus status;
    private Instant completedAt;
}
