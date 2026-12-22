package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.PasswordResetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetJpaRepository extends JpaRepository<PasswordResetEntity, UUID> {
    Optional<PasswordResetEntity> findByDigest(String digest);

    Optional<PasswordResetEntity> findByUserId(UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from PasswordResetEntity r where r.userId = :accountId")
    void deleteByAccount(UUID accountId);
}
