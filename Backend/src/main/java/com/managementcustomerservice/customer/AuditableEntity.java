package com.managementcustomerservice.customer;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;

@MappedSuperclass
abstract class AuditableEntity {
    // PostgreSQL fills the audit metadata from the transaction context.
    @Column(insertable = false, updatable = false)
    Instant createdAt;
    @Column(insertable = false, updatable = false)
    Long createdBy;
    @Column(insertable = false, updatable = false)
    Instant updatedAt;
    @Column(insertable = false, updatable = false)
    Long updatedBy;
    @Column(insertable = false, updatable = false)
    Long deletedBy;
    Instant deletedAt;
}
