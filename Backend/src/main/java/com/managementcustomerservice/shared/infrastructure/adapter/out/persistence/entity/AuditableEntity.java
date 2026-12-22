package com.managementcustomerservice.shared.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

import java.net.InetAddress;
import java.time.Instant;

@Getter
@MappedSuperclass
public abstract class AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // PostgreSQL fills the audit metadata from the transaction context.
    @Column(insertable = false, updatable = false)
    private Instant createdAt;
    @Column(insertable = false, updatable = false)
    private Long createdBy;
    @Column(insertable = false, updatable = false, columnDefinition = "inet")
    private InetAddress createdIp;
    @Column(insertable = false, updatable = false)
    private Instant updatedAt;
    @Column(insertable = false, updatable = false)
    private Long updatedBy;
    @Column(insertable = false, updatable = false, columnDefinition = "inet")
    private InetAddress updatedIp;
    @Column(insertable = false, updatable = false)
    private Long deletedBy;
    @Column(insertable = false, updatable = false, columnDefinition = "inet")
    private InetAddress deletedIp;
    private Instant deletedAt;

    public void retire(Instant moment) {
        deletedAt = moment;
    }
}
