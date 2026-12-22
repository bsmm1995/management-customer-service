package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;

import java.net.InetAddress;
import java.time.Instant;
import java.util.UUID;

@Getter
@MappedSuperclass
public abstract class AuditableEntity {
    // Version 7 starts with the time, so sorting by identifier still lists the newest records first.
    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;
    // PostgreSQL fills the audit metadata from the transaction context.
    @Column(insertable = false, updatable = false)
    private Instant createdAt;
    @Column(insertable = false, updatable = false)
    private UUID createdBy;
    @Column(insertable = false, updatable = false, columnDefinition = "inet")
    private InetAddress createdIp;
    @Column(insertable = false, updatable = false)
    private Instant updatedAt;
    @Column(insertable = false, updatable = false)
    private UUID updatedBy;
    @Column(insertable = false, updatable = false, columnDefinition = "inet")
    private InetAddress updatedIp;
    @Column(insertable = false, updatable = false)
    private UUID deletedBy;
    @Column(insertable = false, updatable = false, columnDefinition = "inet")
    private InetAddress deletedIp;
    private Instant deletedAt;

    public void retire(Instant moment) {
        deletedAt = moment;
    }
}
