package com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.repository;

import com.managementcustomerservice.billing.infrastructure.adapter.out.persistence.entity.PaymentMethodEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodJpaRepository extends JpaRepository<PaymentMethodEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from PaymentMethodEntity m where m.id = :id and m.deletedAt is null")
    Optional<PaymentMethodEntity> findForUpdate(UUID id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select m from PaymentMethodEntity m where m.id = :id and m.deletedAt is null")
    Optional<PaymentMethodEntity> findForReference(UUID id);

    @Query("select m from PaymentMethodEntity m where m.deletedAt is null and m.name ilike :pattern escape '!'")
    Page<PaymentMethodEntity> search(String pattern, Pageable page);
}
