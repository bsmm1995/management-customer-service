package com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.identity.domain.model.AccountStatus;
import com.managementcustomerservice.identity.infrastructure.adapter.out.persistence.entity.SessionEntity;
import com.managementcustomerservice.shared.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SessionJpaRepository extends JpaRepository<SessionEntity, UUID> {
    @Query("""
        select count(s) > 0 from SessionEntity s join StaffEntity a on a.id = s.userId
        where s.id = :id and s.expiresAt > :now and a.id = :accountId and a.role = :role
        and a.status = :status and a.deletedAt is null
        """)
    boolean isActive(UUID id, UUID accountId, Role role, AccountStatus status, Instant now);

    Optional<SessionEntity> findBySecretDigest(String secretDigest);

    Optional<SessionEntity> findByIdAndExpiresAtAfter(UUID id, Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SessionEntity s where s.id = :id")
    void close(UUID id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from SessionEntity s where s.userId = :accountId")
    void closeAll(UUID accountId);
}
