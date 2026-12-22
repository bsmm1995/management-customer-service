package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "password_reset")
@Setter
public class PasswordResetEntity {
    @Id
    @Setter(AccessLevel.NONE)
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;
    private String digest;
    private UUID userId;
    private Instant expiresAt;
}
