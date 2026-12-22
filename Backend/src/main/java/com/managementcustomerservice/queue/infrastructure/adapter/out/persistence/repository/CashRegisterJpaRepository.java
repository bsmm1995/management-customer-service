package com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.queue.infrastructure.adapter.out.persistence.entity.CashRegisterEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface CashRegisterJpaRepository extends JpaRepository<CashRegisterEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from CashRegisterEntity r where r.id = :id and r.deletedAt is null")
    Optional<CashRegisterEntity> findForUpdate(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from CashRegisterEntity r where r.sessionId = :sessionId and r.deletedAt is null")
    Optional<CashRegisterEntity> findBySessionForUpdate(UUID sessionId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "delete from assignments where cashier_id = :cashierId", nativeQuery = true)
    void releaseCashier(UUID cashierId);
}
