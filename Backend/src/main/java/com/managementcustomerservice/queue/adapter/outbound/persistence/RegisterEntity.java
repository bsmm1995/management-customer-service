package com.managementcustomerservice.queue.adapter.outbound.persistence;

import com.managementcustomerservice.shared.adapter.outbound.persistence.AuditableEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * The active session is left out because the counter queries own it.
 */
@Getter
@Setter
@Entity
@Table(name = "registers")
class RegisterEntity extends AuditableEntity {
    private String name;
}
